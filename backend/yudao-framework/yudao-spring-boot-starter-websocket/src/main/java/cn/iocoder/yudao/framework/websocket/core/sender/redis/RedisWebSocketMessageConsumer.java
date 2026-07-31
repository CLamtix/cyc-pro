package cn.iocoder.yudao.framework.websocket.core.sender.redis;

import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;

/**
 * {@link RedisWebSocketMessage} 广播消息的消费者，真正把消息发送出去
 *
 * @author 芋道源码
 */
@RequiredArgsConstructor
public class RedisWebSocketMessageConsumer implements MessageListener {

    private final RedisWebSocketMessageSender redisWebSocketMessageSender;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        RedisWebSocketMessage redisMessage = JsonUtils.parseObject(message.getBody(), RedisWebSocketMessage.class);
        if (redisMessage == null) {
            return;
        }
        redisWebSocketMessageSender.send(redisMessage.getSessionId(),
                redisMessage.getUserType(), redisMessage.getUserId(),
                redisMessage.getMessageType(), redisMessage.getMessageContent());
    }

}
