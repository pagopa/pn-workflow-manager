package it.pagopa.pn.workflowmanager.service.impl;

import it.pagopa.pn.commons.exceptions.PnInternalException;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.CampaignInt;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.CampaignStatus;
import it.pagopa.pn.workflowmanager.middleware.externalclient.pnclient.campaign.PnCampaignClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CampaignServiceImplTest {
    private static final String TEST_CAMPAIGN_ID = "CAMPAIGN-001";
    private static final String TEST_SENDER_ID = "12345678-1234-1234-1234-123456789012";

    @Mock
    private PnCampaignClient pnCampaignClient;

    private CampaignServiceImpl service;

    @BeforeEach
    void setup() {
        service = new CampaignServiceImpl(pnCampaignClient);
    }

    @Test
    void getCampaignByCampaignIdAndSenderIdShouldReturnCampaignWhenStatusInProgress() {
        CampaignInt expected = CampaignInt.builder()
                .campaignId(TEST_CAMPAIGN_ID)
                .senderId(TEST_SENDER_ID)
                .title("Title")
                .status(CampaignStatus.IN_PROGRESS)
                .build();
        when(pnCampaignClient.getCampaign(TEST_CAMPAIGN_ID, TEST_SENDER_ID)).thenReturn(expected);

        CampaignInt result = service.getCampaignByCampaignIdAndSenderId(TEST_CAMPAIGN_ID, TEST_SENDER_ID);

        assertNotNull(result);
        assertEquals(TEST_CAMPAIGN_ID, result.getCampaignId());
        assertEquals(TEST_SENDER_ID, result.getSenderId());
        verify(pnCampaignClient).getCampaign(TEST_CAMPAIGN_ID, TEST_SENDER_ID);
    }

    @Test
    void getCampaignByCampaignIdAndSenderIdShouldThrowWhenStatusIsNotInProgress() {
        CampaignInt draftCampaign = CampaignInt.builder()
                .campaignId(TEST_CAMPAIGN_ID)
                .senderId(TEST_SENDER_ID)
                .status(CampaignStatus.DRAFT)
                .build();
        when(pnCampaignClient.getCampaign(TEST_CAMPAIGN_ID, TEST_SENDER_ID)).thenReturn(draftCampaign);

        PnInternalException thrown = assertThrows(PnInternalException.class,
                () -> service.getCampaignByCampaignIdAndSenderId(TEST_CAMPAIGN_ID, TEST_SENDER_ID));

        assertNotNull(thrown.getProblem().getDetail());
        verify(pnCampaignClient).getCampaign(TEST_CAMPAIGN_ID, TEST_SENDER_ID);
    }
}
