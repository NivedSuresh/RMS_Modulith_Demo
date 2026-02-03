package org.datamate.pos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.modulith.events.EventExternalizationConfiguration;



@Configuration
public class EventConfig {

    @Bean
    EventExternalizationConfiguration eventExternalizationConfiguration() {
        // This tells Modulith: "I don't care if the event comes from a
        // Shared Kernel (library) or a Module. If it has the annotation, send it."
        return EventExternalizationConfiguration.externalizing()
                .select(EventExternalizationConfiguration.annotatedAsExternalized())
                .build();
    }

}
