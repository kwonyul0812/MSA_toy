package com.example.payment.config.graceful;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class GracefulShutdownEventListener implements ApplicationListener<ContextClosedEvent> {

    @Autowired
    private GracefulShutdownHandlerWrapper gracefulShutdownHandlerWrapper;
    @Override
    public void onApplicationEvent(ContextClosedEvent event) {
        log.info(("GRACEFUL_SHUTDOWN_STARTED"));

        gracefulShutdownHandlerWrapper.getGracefulShutdownHandler().shutdown();

        try{
            gracefulShutdownHandlerWrapper.getGracefulShutdownHandler().awaitShutdown();

        } catch (Exception ex) {
            ex.printStackTrace();
            log.error("GRACEFUL_SHUTDOWN_FAILED");
        }
        log.info(("GRACEFUL_SHUTDOWN_FINISHED"));
    }

}
