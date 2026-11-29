package com.example.whatsaapp.redis;



import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RedisConfig {


    @Bean
    public ChannelTopic presenceTopic() {
        return new ChannelTopic("presence");
    }


    @Bean
    public MessageListenerAdapter presenceMessageListenerAdapter(PresenceSubscriber presenceSubscriber) {
        return new MessageListenerAdapter(presenceSubscriber,"handle");
    }

    @Bean
    public RedisMessageListenerContainer container(RedisConnectionFactory redisConnectionFactory,MessageListenerAdapter adapter,ChannelTopic topic) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(redisConnectionFactory);
        container.addMessageListener(adapter,topic);
        return container;
    }





}
