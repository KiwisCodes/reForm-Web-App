package com.reForm.backend.ai.strategy.block;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BlockExecutionRegistry {

    private final Map<String, IBlockExecutionStrategy> strategyMap;
    private final StaticBlockExecutionStrategy defaultFallbackStrategy = new StaticBlockExecutionStrategy();

    public BlockExecutionRegistry(List<IBlockExecutionStrategy> strategies) {
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(
                        s -> s.supports("CONVERSATIONAL") ? "CONVERSATIONAL" : "STATIC",
                        Function.identity(),
                        (existing, replacement) -> existing
                ));
        log.info("✅ [BLOCK EXECUTION REGISTRY INITIALIZED]: Registered {} strategies", strategyMap.size());
    }

    public IBlockExecutionStrategy resolve(String blockType) {
        if (blockType == null || blockType.isBlank()) {
            return defaultFallbackStrategy;
        }
        return strategyMap.getOrDefault(blockType.toUpperCase(), defaultFallbackStrategy);
    }
}
