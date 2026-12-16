package it.pagopa.pn.workflowmanager.service.impl;

import it.pagopa.pn.workflowmanager.exceptions.PnCampaignNotFoundException;
import it.pagopa.pn.workflowmanager.exceptions.PnCampaignStatisticsNotFoundException;
import it.pagopa.pn.workflowmanager.generated.openapi.server.v1.dto.CampaignStatisticsResponse;
import it.pagopa.pn.workflowmanager.middleware.dao.dynamo.CampaignStatisticsEntityDao;
import it.pagopa.pn.workflowmanager.middleware.dao.dynamo.entity.CampaignStatisticsEntity;
import it.pagopa.pn.workflowmanager.middleware.externalclient.pnclient.campaign.PnCampaignClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static it.pagopa.pn.workflowmanager.exceptions.WorkflowManagerExceptionCodes.ERROR_CODE_WORKFLOWMANAGER_CAMPAIGN_NOT_FOUND;
import static it.pagopa.pn.workflowmanager.exceptions.WorkflowManagerExceptionCodes.ERROR_CODE_WORKFLOWMANAGER_CAMPAIGN_STATISTICS_NOT_FOUND;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CampaignStatisticsServiceImplTest {

    private static final String SENDER_ID = "sender-001";
    private static final String CAMPAIGN_ID = "campaign-001";

    @Mock
    private CampaignStatisticsEntityDao dao;
    @Mock
    private PnCampaignClient pnCampaignClient;

    private CampaignStatisticsServiceImpl service;

    @BeforeEach
    void setup() {
        service = new CampaignStatisticsServiceImpl(dao, pnCampaignClient);
    }

    @Test
    void getCampaignStatistics() {
        Instant timestamp = Instant.parse("2026-06-08T19:13:00Z");
        CampaignStatisticsEntity entity = CampaignStatisticsEntity.builder()
                .senderId(SENDER_ID)
                .campaignId(CAMPAIGN_ID)
                .totalAccepted(20)
                .totalSent(15)
                .viewedIO(3)
                .viewedWEB(2)
                .lastCompletedTimestamp(timestamp)
                .build();
        when(dao.get(SENDER_ID, CAMPAIGN_ID)).thenReturn(Optional.of(entity));

        CampaignStatisticsResponse response = service.getCampaignStatistics(SENDER_ID, CAMPAIGN_ID);

        assertEquals(CAMPAIGN_ID, response.getCampaignId());
        assertEquals(timestamp, response.getLastCompletedTimestamp());
        assertEquals(20, response.getStats().getTotalCount());
        assertEquals(15, response.getStats().getSentOnChannelCount());
        assertEquals(5, response.getStats().getViewedCount());
        verify(dao).get(SENDER_ID, CAMPAIGN_ID);
        verifyNoMoreInteractions(dao);
        verifyNoInteractions(pnCampaignClient);
    }

    @Test
    void getCampaignStatisticsWithEmptyCounters() {
        CampaignStatisticsEntity entity = CampaignStatisticsEntity.builder()
                .senderId(SENDER_ID)
                .campaignId(CAMPAIGN_ID)
                .build();
        when(dao.get(SENDER_ID, CAMPAIGN_ID)).thenReturn(Optional.of(entity));

        CampaignStatisticsResponse response = service.getCampaignStatistics(SENDER_ID, CAMPAIGN_ID);

        assertEquals(CAMPAIGN_ID, response.getCampaignId());
        assertEquals(0, response.getStats().getTotalCount());
        assertEquals(0, response.getStats().getViewedCount());
        assertNull(response.getLastCompletedTimestamp());
        verifyNoInteractions(pnCampaignClient);
    }

    @Test
    void getCampaignStatisticsNotFoundWhenCampaignExists() {
        when(dao.get(SENDER_ID, CAMPAIGN_ID)).thenReturn(Optional.empty());
        when(pnCampaignClient.getCampaign(CAMPAIGN_ID, SENDER_ID))
                .thenReturn(it.pagopa.pn.workflowmanager.dto.ext.campaign.Campaign.builder().campaignId(CAMPAIGN_ID).senderId(SENDER_ID).build());

        PnCampaignStatisticsNotFoundException exception = assertThrows(
                PnCampaignStatisticsNotFoundException.class,
                () -> service.getCampaignStatistics(SENDER_ID, CAMPAIGN_ID));

        assertEquals(404, exception.getProblem().getStatus());
        assertEquals("Campaign statistics not found", exception.getProblem().getTitle());
        assertEquals(ERROR_CODE_WORKFLOWMANAGER_CAMPAIGN_STATISTICS_NOT_FOUND,
                exception.getProblem().getErrors().getFirst().getCode());
        verify(pnCampaignClient).getCampaign(CAMPAIGN_ID, SENDER_ID);
        verify(dao).get(SENDER_ID, CAMPAIGN_ID);
        verifyNoMoreInteractions(dao);
    }

    @Test
    void getCampaignStatisticsNotFoundWhenCampaignDoesNotExist() {
        when(dao.get(SENDER_ID, CAMPAIGN_ID)).thenReturn(Optional.empty());
        when(pnCampaignClient.getCampaign(CAMPAIGN_ID, SENDER_ID))
                .thenThrow(new PnCampaignNotFoundException("Campaign with id: " + CAMPAIGN_ID + " Not Found"));

        PnCampaignNotFoundException exception = assertThrows(PnCampaignNotFoundException.class,
                () -> service.getCampaignStatistics(SENDER_ID, CAMPAIGN_ID));

        assertEquals(404, exception.getProblem().getStatus());
        assertEquals(ERROR_CODE_WORKFLOWMANAGER_CAMPAIGN_NOT_FOUND,
                exception.getProblem().getErrors().getFirst().getCode());
        verify(pnCampaignClient).getCampaign(CAMPAIGN_ID, SENDER_ID);
    }

    @Test
    void getCampaignStatisticsPropagatesDaoFailure() {
        RuntimeException expected = new IllegalStateException("DynamoDB unavailable");
        when(dao.get(SENDER_ID, CAMPAIGN_ID)).thenThrow(expected);

        RuntimeException exception = assertThrows(IllegalStateException.class,
                () -> service.getCampaignStatistics(SENDER_ID, CAMPAIGN_ID));

        assertSame(expected, exception);
        verifyNoInteractions(pnCampaignClient);
    }

    @Test
    void getCampaignStatisticsPropagatesCampaignClientFailure() {
        RuntimeException expected = new IllegalStateException("Campaign lookup failed");
        when(dao.get(SENDER_ID, CAMPAIGN_ID)).thenReturn(Optional.empty());
        when(pnCampaignClient.getCampaign(CAMPAIGN_ID, SENDER_ID)).thenThrow(expected);

        RuntimeException exception = assertThrows(IllegalStateException.class,
                () -> service.getCampaignStatistics(SENDER_ID, CAMPAIGN_ID));

        assertSame(expected, exception);
    }
}
