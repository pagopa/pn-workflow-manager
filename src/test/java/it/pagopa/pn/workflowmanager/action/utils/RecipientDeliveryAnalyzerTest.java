package it.pagopa.pn.workflowmanager.action.utils;

import it.pagopa.pn.workflowmanager.dto.ext.campaign.CampaignInt;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.ChannelType;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.WorkflowInt;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.RecipientTypeInt;
import it.pagopa.pn.workflowmanager.dto.timeline.TimelineElementInternal;
import it.pagopa.pn.workflowmanager.dto.timeline.details.*;
import it.pagopa.pn.workflowmanager.exceptions.PnWorkflowException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static it.pagopa.pn.workflowmanager.dto.timeline.details.TimelineElementCategoryInt.*;
import static it.pagopa.pn.workflowmanager.exceptions.WorkflowManagerExceptionCodes.ERROR_CODE_WORKFLOWMANAGER_GENERIC_WORKFLOW_ERROR;
import static it.pagopa.pn.workflowmanager.middleware.queue.consumer.channel_outcome.io.IoEventClassification.FAILED_TO_SEND;
import static it.pagopa.pn.workflowmanager.middleware.queue.consumer.channel_outcome.io.IoEventClassification.SENDER_NOT_ALLOWED;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecipientDeliveryAnalyzerTest {

    @Mock
    private TimelineUtils timelineUtils;

    private RecipientDeliveryAnalyzer analyzer;
    private static final int TEST_REC_INDEX = 0;

    @BeforeEach
    void setup() {
        analyzer = new RecipientDeliveryAnalyzer(timelineUtils);
    }

    @Test
    void getDeliveryInfo_shouldReturnReached_whenRecipientHasBeenReached() {
        // Arrange
        CampaignInt campaign = createCampaign(List.of(ChannelType.IO));
        List<TimelineElementInternal> timelineElements = List.of();

        when(timelineUtils.findFirstReachedElementId(anyList(), eq(TEST_REC_INDEX)))
                .thenReturn(Optional.of("reached_id"));

        // Act
        RecipientDeliveryInfo result = analyzer.getDeliveryInfo(
                timelineElements, campaign, TEST_REC_INDEX, RecipientTypeInt.PF);

        // Assert
        assertEquals(RecipientDeliveryStatus.REACHED, result.status());
        assertEquals("reached_id", result.sourceElementId());
        verify(timelineUtils).findFirstReachedElementId(eq(timelineElements), eq(TEST_REC_INDEX));
    }

    @Test
    void getDeliveryInfo_shouldReturnUndeliverable_whenAllChannelsHaveSkipOrFeedback() {
        // Arrange
        CampaignInt campaign = createCampaign(List.of(ChannelType.IO, ChannelType.EMAIL, ChannelType.SMS));
        List<TimelineElementInternal> timelineElements = createTimelineWithAllChannelsFailed();

        when(timelineUtils.findFirstReachedElementId(anyList(), eq(TEST_REC_INDEX)))
                .thenReturn(Optional.empty());

        // Act
        RecipientDeliveryInfo result = analyzer.getDeliveryInfo(
                timelineElements, campaign, TEST_REC_INDEX, RecipientTypeInt.PF);

        // Assert
        assertEquals(RecipientDeliveryStatus.UNDELIVERABLE, result.status());
        assertNull(result.sourceElementId());
    }

    @Test
    void getDeliveryInfo_shouldReturnUndeliverable_whenOnlyIoChannelAndHasFeedback() {
        // Arrange
        CampaignInt campaign = createCampaign(List.of(ChannelType.IO));
        List<TimelineElementInternal> timelineElements = createTimelineWithAppIoFeedback();

        when(timelineUtils.findFirstReachedElementId(anyList(), eq(TEST_REC_INDEX)))
                .thenReturn(Optional.empty());

        // Act
        RecipientDeliveryInfo result = analyzer.getDeliveryInfo(
                timelineElements, campaign, TEST_REC_INDEX, RecipientTypeInt.PF);

        // Assert
        assertEquals(RecipientDeliveryStatus.UNDELIVERABLE, result.status());
        assertNull(result.sourceElementId());
    }

    @Test
    void getDeliveryInfo_shouldReturnUnreached_whenOnlyIoChannelAndHasNegativeFeedback() {
        // Arrange
        CampaignInt campaign = createCampaign(List.of(ChannelType.IO));
        List<TimelineElementInternal> timelineElements = createTimelineWithAppIoNegativeFeedback();

        when(timelineUtils.findFirstReachedElementId(anyList(), eq(TEST_REC_INDEX)))
                .thenReturn(Optional.empty());

        // Act
        RecipientDeliveryInfo result = analyzer.getDeliveryInfo(
                timelineElements, campaign, TEST_REC_INDEX, RecipientTypeInt.PF);

        // Assert
        assertEquals(RecipientDeliveryStatus.UNREACHED, result.status());
        assertNull(result.sourceElementId());
    }

    @Test
    void getDeliveryInfo_shouldReturnUndeliverable_whenOnlyEmailChannelAndHasSkip() {
        // Arrange
        CampaignInt campaign = createCampaign(List.of(ChannelType.EMAIL));
        List<TimelineElementInternal> timelineElements = createTimelineWithEmailSkip();

        when(timelineUtils.findFirstReachedElementId(anyList(), eq(TEST_REC_INDEX)))
                .thenReturn(Optional.empty());

        // Act
        RecipientDeliveryInfo result = analyzer.getDeliveryInfo(
                timelineElements, campaign, TEST_REC_INDEX, RecipientTypeInt.PF);

        // Assert
        assertEquals(RecipientDeliveryStatus.UNDELIVERABLE, result.status());
        assertNull(result.sourceElementId());
    }

    @Test
    void getDeliveryInfo_shouldReturnUndeliverable_whenOnlySmsChannelAndHasSkip() {
        // Arrange
        CampaignInt campaign = createCampaign(List.of(ChannelType.SMS));
        List<TimelineElementInternal> timelineElements = createTimelineWithSmsSkip();

        when(timelineUtils.findFirstReachedElementId(anyList(), eq(TEST_REC_INDEX)))
                .thenReturn(Optional.empty());

        // Act
        RecipientDeliveryInfo result = analyzer.getDeliveryInfo(
                timelineElements, campaign, TEST_REC_INDEX, RecipientTypeInt.PF);

        // Assert
        assertEquals(RecipientDeliveryStatus.UNDELIVERABLE, result.status());
        assertNull(result.sourceElementId());
    }

    @Test
    void getDeliveryInfo_shouldHandlePgRecipientType() {
        // Arrange
        CampaignInt campaign = createCampaignForRecipientType(List.of(ChannelType.IO), RecipientTypeInt.PG);
        List<TimelineElementInternal> timelineElements = createTimelineWithAppIoFeedback();

        when(timelineUtils.findFirstReachedElementId(anyList(), eq(TEST_REC_INDEX)))
                .thenReturn(Optional.empty());

        // Act
        RecipientDeliveryInfo result = analyzer.getDeliveryInfo(
                timelineElements, campaign, TEST_REC_INDEX, RecipientTypeInt.PG);

        // Assert
        assertEquals(RecipientDeliveryStatus.UNDELIVERABLE, result.status());
        assertNull(result.sourceElementId());
    }

    @Test
    void getDeliveryInfo_shouldThrowPnWorkflowError_whenNoChannelsConfigured() {
        // Arrange
        CampaignInt campaign = createCampaign(List.of());
        List<TimelineElementInternal> timelineElements = List.of();

        when(timelineUtils.findFirstReachedElementId(anyList(), eq(TEST_REC_INDEX)))
                .thenReturn(Optional.empty());

        // Act
        PnWorkflowException exception = assertThrows(
                PnWorkflowException.class,
                () -> analyzer.getDeliveryInfo(timelineElements, campaign, TEST_REC_INDEX, RecipientTypeInt.PF)
        );

        // Assert
        assertEquals(ERROR_CODE_WORKFLOWMANAGER_GENERIC_WORKFLOW_ERROR,
                exception.getProblem().getErrors().getFirst().getCode());
    }

    @Test
    /*
    * Campagna con canale IO ed EMAIL
    * IO: Esiste feedback
    * */
    void getDeliveryInfo_shouldReturnUnreached_whenNoChannelConditionsMet() {
        // Arrange
        CampaignInt campaign = createCampaign(List.of(ChannelType.IO, ChannelType.EMAIL));
        List<TimelineElementInternal> timelineElements = createTimelineWithAppIoFeedbackAndSendEmail();

        when(timelineUtils.findFirstReachedElementId(anyList(), eq(TEST_REC_INDEX)))
                .thenReturn(Optional.empty());

        // Act
        RecipientDeliveryInfo result = analyzer.getDeliveryInfo(
                timelineElements, campaign, TEST_REC_INDEX, RecipientTypeInt.PF);

        // Assert
        assertEquals(RecipientDeliveryStatus.UNREACHED, result.status());
        assertNull(result.sourceElementId());
    }

    private CampaignInt createCampaign(List<ChannelType> channels) {
        return createCampaignForRecipientType(channels, RecipientTypeInt.PF);
    }

    private CampaignInt createCampaignForRecipientType(List<ChannelType> channels, RecipientTypeInt recipientType) {
        List<WorkflowInt> workflow = channels.stream()
                .map(channel -> WorkflowInt.builder()
                        .channel(channel)
                        .recipientType(Set.of(recipientType))
                        .build())
                .toList();

        return CampaignInt.builder()
                .workflow(workflow)
                .build();
    }

    private List<TimelineElementInternal> createTimelineWithAllChannelsFailed() {
        List<TimelineElementInternal> timeline = new ArrayList<>();
        timeline.addAll(createTimelineWithAppIoFeedback());
        timeline.addAll(createTimelineWithEmailSkip());
        timeline.addAll(createTimelineWithSmsSkip());
        return timeline;
    }

    private List<TimelineElementInternal> createTimelineWithAppIoFeedback() {
        SendDigitalMessageFeedbackDetailsInt details = SendDigitalMessageFeedbackDetailsInt.builder()
                .recIndex(TEST_REC_INDEX)
                .channel(DigitalChannelsInt.IO)
                .deliveryDetail(DigitalDeliveryDetailsInt.builder().code(SENDER_NOT_ALLOWED.name()).build())
                .build();

        TimelineElementInternal element = TimelineElementInternal.builder()
                .category(SEND_DIGITAL_MESSAGE_FEEDBACK)
                .details(details)
                .build();

        return List.of(element);
    }

    private List<TimelineElementInternal> createTimelineWithAppIoNegativeFeedback() {
        SendDigitalMessageFeedbackDetailsInt details = SendDigitalMessageFeedbackDetailsInt.builder()
                .recIndex(TEST_REC_INDEX)
                .channel(DigitalChannelsInt.IO)
                .deliveryDetail(DigitalDeliveryDetailsInt.builder().code(FAILED_TO_SEND.name()).build())
                .build();

        TimelineElementInternal element = TimelineElementInternal.builder()
                .category(SEND_DIGITAL_MESSAGE_FEEDBACK)
                .details(details)
                .build();

        return List.of(element);
    }

    private List<TimelineElementInternal> createTimelineWithAppIoFeedbackAndSendEmail() {
        SendDigitalMessageFeedbackDetailsInt details = SendDigitalMessageFeedbackDetailsInt.builder()
                .recIndex(TEST_REC_INDEX)
                .channel(DigitalChannelsInt.IO)
                .deliveryDetail(DigitalDeliveryDetailsInt.builder().code(SENDER_NOT_ALLOWED.name()).build())
                .build();

        TimelineElementInternal element = TimelineElementInternal.builder()
                .category(SEND_DIGITAL_MESSAGE_FEEDBACK)
                .details(details)
                .build();

        SendDigitalMessageDetailsInt emailDetails = SendDigitalMessageDetailsInt.builder()
                .recIndex(TEST_REC_INDEX)
                .channel(DigitalChannelsInt.EMAIL)
                .build();

        TimelineElementInternal emailElement = TimelineElementInternal.builder()
                .category(SEND_DIGITAL_MESSAGE)
                .details(emailDetails)
                .build();

        return List.of(element, emailElement);
    }

    private List<TimelineElementInternal> createTimelineWithEmailSkip() {
        SendDigitalMessageSkipDetailsInt details = SendDigitalMessageSkipDetailsInt.builder()
                .recIndex(RecipientDeliveryAnalyzerTest.TEST_REC_INDEX)
                .channel(DigitalChannelsInt.EMAIL)
                .build();

        TimelineElementInternal element = TimelineElementInternal.builder()
                .category(SEND_DIGITAL_MESSAGE_SKIP)
                .details(details)
                .build();

        return List.of(element);
    }

    private List<TimelineElementInternal> createTimelineWithSmsSkip() {
        SendDigitalMessageSkipDetailsInt details = SendDigitalMessageSkipDetailsInt.builder()
                .recIndex(RecipientDeliveryAnalyzerTest.TEST_REC_INDEX)
                .channel(DigitalChannelsInt.SMS)
                .build();

        TimelineElementInternal element = TimelineElementInternal.builder()
                .category(SEND_DIGITAL_MESSAGE_SKIP)
                .details(details)
                .build();

        return List.of(element);
    }
}
