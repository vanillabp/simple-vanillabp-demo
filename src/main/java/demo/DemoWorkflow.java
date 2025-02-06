package demo;

import io.vanillabp.spi.process.ProcessService;
import io.vanillabp.spi.service.BpmnProcess;
import io.vanillabp.spi.service.TaskId;
import io.vanillabp.spi.service.WorkflowService;
import io.vanillabp.spi.service.WorkflowTask;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@WorkflowService(workflowAggregateClass = DemoAggregate.class, bpmnProcess = @BpmnProcess(bpmnProcessId = "DemoWorkflow"))
@Transactional()
public class DemoWorkflow {

    private static final Logger logger = LoggerFactory.getLogger(DemoWorkflow.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private ProcessService<DemoAggregate> processService;

    public void startDemo(final String id) throws Exception {
        
        var demo = new DemoAggregate();
        demo.setId(id);
        demo = processService.startWorkflow(demo);

        logger.info("Run: {}", demo.getId());

    }

    public void requestDemo(final String id) throws Exception {
        
        var demo = new DemoAggregate();
        demo.setId(id);
        demo = processService.correlateMessage(demo, "Start");

        logger.info("Run: {}", demo.getId());

    }

    public void continueDemo(final DemoAggregate demo) throws Exception {
        
        processService.correlateMessage(demo, "Continue");

        logger.info("Continue: {}", demo.getId());

    }
    
    @WorkflowTask
    public void processTask(
            final DemoAggregate demo,
            @TaskId final String taskId) throws Exception {

        logger.info("UserTask ID: '{}' -> {}", taskId, entityManager.contains(demo));

    }
/*
    @UserTaskDetailsProvider(taskDefinition = "processTask")
    public UserTaskDetails processTaskDetails(
            final PrefilledUserTaskDetails details) {

        return details;

    }
*/
    public void completeUserTask(
            final DemoAggregate demo,
            final String taskId) {

        demo.setSuccess(
                Integer.parseInt(demo.getId()) % 2 == 0);
        
        processService.completeUserTask(demo, taskId);
        
    }
    
    @WorkflowTask(taskDefinition = "logError")
    public void logErrorOnFailure(
            final DemoAggregate demo) {
        
        logger.info("error");
        demo.setSuccess(true);
        
    }
    
}
