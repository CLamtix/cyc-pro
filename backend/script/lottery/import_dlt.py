import argparse
import json
import logging
import time
from decimal import Decimal, InvalidOperation
from pathlib import Path

import pymysql

SORT_NATURAL = "natural_sort"
SORT_DRAW_ORDER = "draw_order"
BATCH_SIZE = 100

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s",
)
logger = logging.getLogger("import_dlt")


def parse_decimal(value):
    if value is None or value in ("", "---", "-1"):
        return None
    normalized = str(value).replace(",", "")
    try:
        return Decimal(normalized)
    except InvalidOperation:
        return None


def parse_long(value):
    if value is None or value in ("", "---"):
        return None
    normalized = str(value).replace(",", "")
    try:
        return int(normalized)
    except ValueError:
        return None


def parse_numbers(number_str):
    if not number_str:
        return None
    parts = number_str.strip().split()
    if len(parts) < 7:
        return None
    return [int(part) for part in parts[:7]]


def fetch_existing_draws(cursor, draw_nums, tenant_id):
    if not draw_nums:
        return {}
    placeholders = ",".join(["%s"] * len(draw_nums))
    cursor.execute(
        f"""
        SELECT id, lottery_draw_num FROM dlt_draw
        WHERE tenant_id = %s AND deleted = b'0' AND lottery_draw_num IN ({placeholders})
        """,
        [tenant_id, *draw_nums],
    )
    return {row["lottery_draw_num"]: row["id"] for row in cursor.fetchall()}


def upsert_batch(cursor, batch, tenant_id):
    draw_nums = [item["lotteryDrawNum"] for item in batch]
    exist_map = fetch_existing_draws(cursor, draw_nums, tenant_id)

    update_ids = []
    draw_id_map = {}

    for item in batch:
        lottery_draw_num = item["lotteryDrawNum"]
        draw_values = (
            lottery_draw_num,
            item["lotteryDrawTime"],
            item.get("lotteryDrawStatus"),
            item.get("lotteryGameName"),
            item.get("lotteryGameNum"),
            parse_decimal(item.get("totalSaleAmount")),
            parse_decimal(item.get("poolBalance")),
            parse_decimal(item.get("poolBalanceAfterdraw")),
            item.get("drawPdfUrl"),
        )
        if lottery_draw_num in exist_map:
            draw_id = exist_map[lottery_draw_num]
            cursor.execute(
                """
                UPDATE dlt_draw
                SET lottery_draw_time = %s,
                    lottery_draw_status = %s,
                    lottery_game_name = %s,
                    lottery_game_num = %s,
                    total_sale_amount = %s,
                    pool_balance = %s,
                    pool_balance_afterdraw = %s,
                    draw_pdf_url = %s,
                    updater = 'import_script',
                    update_time = NOW()
                WHERE id = %s
                """,
                (*draw_values[1:], draw_id),
            )
            update_ids.append(draw_id)
        else:
            cursor.execute(
                """
                INSERT INTO dlt_draw (
                    lottery_draw_num, lottery_draw_time, lottery_draw_status,
                    lottery_game_name, lottery_game_num, total_sale_amount,
                    pool_balance, pool_balance_afterdraw, draw_pdf_url,
                    tenant_id, creator, updater
                ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, 'import_script', 'import_script')
                """,
                (*draw_values, tenant_id),
            )
            draw_id = cursor.lastrowid
        draw_id_map[lottery_draw_num] = draw_id

    if update_ids:
        placeholders = ",".join(["%s"] * len(update_ids))
        cursor.execute(f"DELETE FROM dlt_draw_number WHERE draw_id IN ({placeholders})", update_ids)
        cursor.execute(f"DELETE FROM dlt_prize_level WHERE draw_id IN ({placeholders})", update_ids)

    number_rows = []
    prize_rows = []
    for item in batch:
        draw_id = draw_id_map[item["lotteryDrawNum"]]
        for sort_type, number_key in (
            (SORT_NATURAL, "lotteryDrawResult"),
            (SORT_DRAW_ORDER, "lotteryUnsortDrawresult"),
        ):
            numbers = parse_numbers(item.get(number_key))
            if numbers:
                number_rows.append((draw_id, sort_type, *numbers, tenant_id))

        for prize in item.get("prizeLevelList") or []:
            stake_amount = parse_decimal(prize.get("stakeAmountFormat"))
            if stake_amount is None:
                stake_amount = parse_decimal(prize.get("stakeAmount"))
            prize_rows.append(
                (
                    draw_id,
                    prize.get("prizeLevel"),
                    prize.get("sort"),
                    prize.get("group"),
                    prize.get("awardType"),
                    parse_long(prize.get("stakeCount")),
                    stake_amount,
                    prize.get("stakeAmountFormat"),
                    parse_decimal(prize.get("totalPrizeamount")),
                    prize.get("lotteryCondition"),
                    tenant_id,
                )
            )

    if number_rows:
        cursor.executemany(
            """
            INSERT INTO dlt_draw_number (
                draw_id, sort_type, red1, red2, red3, red4, red5, blue1, blue2,
                tenant_id, creator, updater
            ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, 'import_script', 'import_script')
            """,
            number_rows,
        )
    if prize_rows:
        cursor.executemany(
            """
            INSERT INTO dlt_prize_level (
                draw_id, prize_level, sort, group_code, award_type,
                stake_count, stake_amount, stake_amount_format, total_prize_amount,
                lottery_condition, tenant_id, creator, updater
            ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, 'import_script', 'import_script')
            """,
            prize_rows,
        )


def main():
    parser = argparse.ArgumentParser(description="导入大乐透历史开奖 JSON 到 MySQL")
    parser.add_argument(
        "--json",
        default="/Users/caol/Desktop/dlt_history_list.json",
        help="JSON 文件路径",
    )
    parser.add_argument("--host", default="192.168.1.200")
    parser.add_argument("--port", type=int, default=3306)
    parser.add_argument("--user", default="root")
    parser.add_argument("--password", default="123456")
    parser.add_argument("--database", default="ruoyi-vue-pro")
    parser.add_argument("--tenant-id", type=int, default=1, help="租户编号")
    args = parser.parse_args()

    start = time.time()
    json_path = Path(args.json)
    if not json_path.exists():
        raise FileNotFoundError(f"JSON 文件不存在: {json_path}")

    logger.info("开始导入 file=%s size=%s tenantId=%s", json_path, json_path.stat().st_size, args.tenant_id)
    with json_path.open("r", encoding="utf-8") as file:
        data = json.load(file)
    logger.info("JSON 解析完成 records=%s", len(data))

    connection = pymysql.connect(
        host=args.host,
        port=args.port,
        user=args.user,
        password=args.password,
        database=args.database,
        charset="utf8mb4",
        cursorclass=pymysql.cursors.DictCursor,
        autocommit=False,
    )

    try:
        with connection.cursor() as cursor:
            for index in range(0, len(data), BATCH_SIZE):
                batch = data[index : index + BATCH_SIZE]
                batch_no = index // BATCH_SIZE + 1
                batch_total = (len(data) + BATCH_SIZE - 1) // BATCH_SIZE
                batch_start = time.time()
                upsert_batch(cursor, batch, args.tenant_id)
                connection.commit()
                logger.info(
                    "第 %s/%s 批完成 size=%s costMs=%s",
                    batch_no,
                    batch_total,
                    len(batch),
                    int((time.time() - batch_start) * 1000),
                )
        logger.info("导入完成 records=%s durationMs=%s", len(data), int((time.time() - start) * 1000))
    except Exception:
        connection.rollback()
        logger.exception("导入失败，已回滚当前批次")
        raise
    finally:
        connection.close()


if __name__ == "__main__":
    main()
