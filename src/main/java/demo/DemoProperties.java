package demo;

import io.vanillabp.springboot.modules.WorkflowModuleIdAwareProperties;
import io.vanillabp.springboot.modules.WorkflowModuleProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "demo")
public class DemoProperties implements WorkflowModuleIdAwareProperties {

    public static final String WORKFLOW_MODULE_ID = "Demo";

    @Bean
    public static WorkflowModuleProperties demoProps() {
        return new WorkflowModuleProperties(DemoProperties.class, WORKFLOW_MODULE_ID);
    }

    @Override
    public String getWorkflowModuleId() {
        return WORKFLOW_MODULE_ID;
    }
}