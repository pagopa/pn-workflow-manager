package it.pagopa.pn.workflowmanager.middleware.externalclient.pnclient.campaign;

import it.pagopa.pn.workflowmanager.dto.ext.campaign.Campaign;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.ChannelType;
import it.pagopa.pn.workflowmanager.exceptions.PnCampaignNotFoundException;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.api.CampaignsApi;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.model.CampaignStatus;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.model.DesiredFeedbackType;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.model.GetCampaign200Response;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.model.RecipientType;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.model.Workflow;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.model.WorkflowStep;
import it.pagopa.pn.workflowmanager.service.mapper.CampaignMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.HttpClientErrorException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PnCampaignClientImplTest {
    @Mock
    private CampaignsApi campaignsApi;

    private PnCampaignClient pnCampaignClient;

    @BeforeEach
    void setUp() {
        pnCampaignClient = new PnCampaignClientImpl(campaignsApi, new CampaignMapper());
    }

    @Test
    void getCampaignMapsResponse() {
        String campaignId = "campaign-1";
        String senderId = "5b994d4a-0fa8-47ac-9c7b-354f1d44a1ce";
        GetCampaign200Response response = new GetCampaign200Response()
                .campaignId(campaignId)
                .senderId(UUID.fromString(senderId))
                .status(CampaignStatus.IN_PROGRESS)
                .workflow(new Workflow()
                        .stopOnViewed(true)
                        .stopOnPaid(false)
                        .steps(List.of(new WorkflowStep()
                                .channel(it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.model.ChannelType.EMAIL)
                                .recipientType(Set.of(RecipientType.PF))
                                .desiredFeedback(Set.of(DesiredFeedbackType.SENT))
                                .timeout("PT24H")
                                .sensitiveContent(true))));

        when(campaignsApi.getCampaign(campaignId, UUID.fromString(senderId), true)).thenReturn(response);

        Campaign campaign = pnCampaignClient.getCampaign(campaignId, senderId);

        assertNotNull(campaign);
        assertEquals(campaignId, campaign.getCampaignId());
        assertEquals(senderId, campaign.getSenderId());
        assertEquals(ChannelType.EMAIL, campaign.getWorkflow().getFirst().getChannel());
        assertEquals(true, campaign.getSensitiveContent());
        verify(campaignsApi).getCampaign(campaignId, UUID.fromString(senderId), true);
    }

    @Test
    void getCampaignThrowsPnCampaignNotFoundExceptionOn404() {
        String campaignId = "campaign-1";
        String senderId = "5b994d4a-0fa8-47ac-9c7b-354f1d44a1ce";

        when(campaignsApi.getCampaign(campaignId, UUID.fromString(senderId), true))
                .thenThrow(HttpClientErrorException.create(
                        org.springframework.http.HttpStatus.NOT_FOUND,
                        "Not Found",
                        HttpHeaders.EMPTY,
                        new byte[0],
                        StandardCharsets.UTF_8
                ));

        assertThrows(PnCampaignNotFoundException.class, () -> pnCampaignClient.getCampaign(campaignId, senderId));
    }
}
