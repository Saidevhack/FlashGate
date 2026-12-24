package com.flashgate.config;

import com.flashgate.application.port.in.WaitingRoomUseCase;
import com.flashgate.application.port.out.PendingHoldPort;
import com.flashgate.application.port.out.WaitingRoomPort;
import com.flashgate.application.service.WaitingRoomService;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires the virtual waiting room application service with environment-configured batch and TTL settings.
 */
@Configuration
public class WaitingRoomConfig {

    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient(
            @Value("${spring.data.redis.host}") String host,
            @Value("${spring.data.redis.port}") int port,
            @Value("${spring.data.redis.password:}") String password,
            @Value("${spring.data.redis.ssl.enabled:false}") boolean sslEnabled
    ) {
        Config config = new Config();
        String scheme = sslEnabled ? "rediss://" : "redis://";
        var serverConfig = config.useSingleServer().setAddress(scheme + host + ":" + port);
        if (password != null && !password.isBlank()) {
            serverConfig.setPassword(password);
        }
        return Redisson.create(config);
    }

    @Bean
    public WaitingRoomUseCase waitingRoomUseCase(
            WaitingRoomPort waitingRoomPort,
            PendingHoldPort pendingHoldPort,
            @Value("${queue.active-ttl-ms}") long activeTtlMs,
            @Value("${queue.admission-batch-size}") int admissionBatchSize
    ) {
        return new WaitingRoomService(waitingRoomPort, pendingHoldPort, activeTtlMs, admissionBatchSize);
    }
}

