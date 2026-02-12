package com.masaratx.filemanagement.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Async file event processor that inherits tenant context
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AsyncFileEventProcessor {

    private final FileEventProcessor fileEventProcessor;

    @Async("tenantAwareTaskExecutor")
    public void processFileEventAsync(FileEvent event) {
        log.info("Processing file event asynchronously: type={}, fileId={}", event.getEventType(), event.getFileId());
        fileEventProcessor.processFileEvent(event);
    }
}

