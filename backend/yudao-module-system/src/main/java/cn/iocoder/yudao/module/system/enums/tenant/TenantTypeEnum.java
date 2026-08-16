package cn.iocoder.yudao.module.system.enums.tenant;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 租户类型
 */
@Getter
@AllArgsConstructor
public enum TenantTypeEnum implements ArrayValuable<Integer> {

    SYSTEM(1, "系统租户"),
    NORMAL(2, "普通租户");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(TenantTypeEnum::getType).toArray(Integer[]::new);

    /**
     * 类型
     */
    private final Integer type;
    /**
     * 名字
     */
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
