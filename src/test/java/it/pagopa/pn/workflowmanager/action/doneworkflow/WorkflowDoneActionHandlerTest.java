package it.pagopa.pn.workflowmanager.action.doneworkflow;

import it.pagopa.pn.workflowmanager.action.utils.RecipientDeliveryAnalyzer;
import it.pagopa.pn.workflowmanager.action.utils.RecipientDeliveryInfo;
import it.pagopa.pn.workflowmanager.action.utils.RecipientDeliveryStatus;
import it.pagopa.pn.workflowmanager.dto.action.details.WorkflowDoneDetails;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.CampaignInt;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.DesiredFeedbackType;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.NotificationInt;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.NotificationRecipientInt;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.NotificationSenderInt;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.RecipientTypeInt;
import it.pagopa.pn.workflowmanager.dto.timeline.TimelineElementInternal;
import it.pagopa.pn.workflowmanager.dto.timeline.details.TimelineElementCategoryInt;
import it.pagopa.pn.workflowmanager.exceptions.PnEventRouterException;
import it.pagopa.pn.workflowmanager.service.CampaignService;
import it.pagopa.pn.workflowmanager.service.NotificationService;
import it.pagopa.pn.workflowmanager.service.WorkflowClosureTimelineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkflowDoneActionHandlerTest {

    @Mock
    private NotificationService notificationService;

    @Mock
    private CampaignService campaignService;

    @Mock
    private RecipientDeliveryAnalyzer recipientDeliveryAnalyzer;

    @Mock
    private WorkflowClosureTimelineService workflowClosureTimelineService;

    private WorkflowDoneActionHandler handler;

    private static final String TEST_IUN = "TEST-IUN-001";
    private static final int TEST_REC_INDEX = 0;
    private static final String TEST_TIMELINE_ID = "TIMELINE-001";
    private static final String TEST_CAMPAIGN_ID = "CAMPAIGN-001";
    private static final String TEST_PA_ID = "PA-001";
    private static final DesiredFeedbackType TEST_COMPLETION_FEEDBACK = DesiredFeedbackType.RECEIVED;

    @BeforeEach
    void setup() {
        handler = new WorkflowDoneActionHandler(
                notificationService,
                campaignService,
                recipientDeliveryAnalyzer,
                workflowClosureTimelineService
        );
    }

    @Test
    void doneWorkflowAction_shouldCreateReachedTimelineElement_whenRecipientIsReached() {
        // Arrange
        NotificationInt notification = createMockNotification();
        CampaignInt campaign = createMockCampaign();
        TimelineElementInternal timelineElement = createMockTimelineElement(TimelineElementCategoryInt.WORKFLOW_DONE_REACHED);
        WorkflowDoneDetails workflowDoneDetails = createMockWorkflowDoneDetails();

        when(notificationService.getInformalNotificationByIun(TEST_IUN)).thenReturn(notification);
        when(campaignService.getCampaignByCampaignIdAndSenderId(TEST_CAMPAIGN_ID, TEST_PA_ID)).thenReturn(campaign);
        when(recipientDeliveryAnalyzer.getDeliveryInfo(eq(List.of(timelineElement)), eq(campaign), eq(TEST_REC_INDEX),
                eq(RecipientTypeInt.PF))).thenReturn(new RecipientDeliveryInfo(RecipientDeliveryStatus.REACHED, TEST_TIMELINE_ID));
        // Act
        handler.doneWorkflowAction(List.of(timelineElement), TEST_IUN, TEST_REC_INDEX, TEST_TIMELINE_ID, workflowDoneDetails);

        // Assert
        verify(notificationService).getInformalNotificationByIun(TEST_IUN);
        verify(campaignService).getCampaignByCampaignIdAndSenderId(TEST_CAMPAIGN_ID, TEST_PA_ID);
        verify(recipientDeliveryAnalyzer).getDeliveryInfo(eq(List.of(timelineElement)),eq(campaign), eq(TEST_REC_INDEX),
                eq(RecipientTypeInt.PF));
        verify(workflowClosureTimelineService).saveWorkflowDoneReachedTimelineElement(
                TEST_REC_INDEX, TEST_TIMELINE_ID, notification, TEST_COMPLETION_FEEDBACK, List.of(timelineElement));
    }

    @Test
    void doneWorkflowAction_shouldCreateUnreachedTimelineElement_whenRecipientIsUnreached() {
        // Arrange
        NotificationInt notification = createMockNotification();
        CampaignInt campaign = createMockCampaign();
        TimelineElementInternal timelineElement = createMockTimelineElement(TimelineElementCategoryInt.WORKFLOW_DONE_UNREACHED);
        WorkflowDoneDetails workflowDoneDetails = createMockWorkflowDoneDetails();

        when(notificationService.getInformalNotificationByIun(TEST_IUN)).thenReturn(notification);
        when(campaignService.getCampaignByCampaignIdAndSenderId(TEST_CAMPAIGN_ID, TEST_PA_ID)).thenReturn(campaign);
        when(recipientDeliveryAnalyzer.getDeliveryInfo(eq(List.of(timelineElement)),eq(campaign), eq(TEST_REC_INDEX),
                eq(RecipientTypeInt.PF))).thenReturn(new RecipientDeliveryInfo(RecipientDeliveryStatus.UNREACHED));
        // Act
        handler.doneWorkflowAction(List.of(timelineElement), TEST_IUN, TEST_REC_INDEX, TEST_TIMELINE_ID, workflowDoneDetails);

        // Assert
        verify(notificationService).getInformalNotificationByIun(TEST_IUN);
        verify(campaignService).getCampaignByCampaignIdAndSenderId(TEST_CAMPAIGN_ID, TEST_PA_ID);
        verify(recipientDeliveryAnalyzer).getDeliveryInfo(eq(List.of(timelineElement)),eq(campaign), eq(TEST_REC_INDEX),
                eq(RecipientTypeInt.PF));
        verify(workflowClosureTimelineService).saveWorkflowDoneUnreachedTimelineElement(
                TEST_REC_INDEX, TEST_TIMELINE_ID, notification, TEST_COMPLETION_FEEDBACK, List.of(timelineElement));
    }

    @Test
    void doneWorkflowAction_shouldThrowException_whenRecipientIsUndeliverable() {
        // Arrange
        NotificationInt notification = createMockNotification();
        CampaignInt campaign = createMockCampaign();
        WorkflowDoneDetails workflowDoneDetails = createMockWorkflowDoneDetails();

        when(notificationService.getInformalNotificationByIun(TEST_IUN)).thenReturn(notification);
        when(campaignService.getCampaignByCampaignIdAndSenderId(TEST_CAMPAIGN_ID, TEST_PA_ID)).thenReturn(campaign);
        when(recipientDeliveryAnalyzer.getDeliveryInfo(eq(List.of()), eq(campaign), eq(TEST_REC_INDEX),
                eq(RecipientTypeInt.PF))).thenReturn(new RecipientDeliveryInfo(RecipientDeliveryStatus.UNDELIVERABLE));

        // Act & Assert
         assertThrows(PnEventRouterException.class,
                () -> handler.doneWorkflowAction(List.of(), TEST_IUN, TEST_REC_INDEX, TEST_TIMELINE_ID, workflowDoneDetails));


        verify(notificationService).getInformalNotificationByIun(TEST_IUN);
        verify(campaignService).getCampaignByCampaignIdAndSenderId(TEST_CAMPAIGN_ID, TEST_PA_ID);
        verify(recipientDeliveryAnalyzer).getDeliveryInfo(eq(List.of()), eq(campaign), eq(TEST_REC_INDEX),
                eq(RecipientTypeInt.PF));
        verifyNoInteractions(workflowClosureTimelineService);
    }

    private NotificationInt createMockNotification() {
        NotificationSenderInt sender = NotificationSenderInt.builder()
                .paId(TEST_PA_ID)
                .build();

        NotificationRecipientInt recipient = NotificationRecipientInt.builder()
                .recipientType(RecipientTypeInt.PF)
                .build();

        return NotificationInt.builder()
                .iun(TEST_IUN)
                .campaignId(TEST_CAMPAIGN_ID)
                .sender(sender)
                .recipients(List.of(recipient))
                .build();
    }

    private CampaignInt createMockCampaign() {
        CampaignInt campaign = new CampaignInt();
        campaign.setCampaignId(TEST_CAMPAIGN_ID);
        return campaign;
    }

    private TimelineElementInternal createMockTimelineElement(TimelineElementCategoryInt category) {
        return TimelineElementInternal.builder()
                .iun(TEST_IUN)
                .category(category)
                .build();
    }

    private WorkflowDoneDetails createMockWorkflowDoneDetails() {
        return WorkflowDoneDetails.builder()
                .completionFeedback(TEST_COMPLETION_FEEDBACK)
                .build();
    }
}
