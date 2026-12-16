package it.pagopa.pn.workflowmanager.middleware.externalclient.pnclient.campaign;

import it.pagopa.pn.workflowmanager.dto.ext.campaign.Campaign;
import it.pagopa.pn.workflowmanager.exceptions.PnCampaignNotFoundException;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.api.CampaignsApi;
import it.pagopa.pn.workflowmanager.service.mapper.CampaignMapper;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import java.util.UUID;

@CustomLog
@RequiredArgsConstructor
@Component
public class PnCampaignClientImpl implements PnCampaignClient {
    private final CampaignsApi campaignsApi;
    private final CampaignMapper campaignMapper;

    @Override
    public Campaign getCampaign(String campaignId, String senderId) {
        log.logInvokingExternalService(CLIENT_NAME, GET_CAMPAIGN);
        try {
            return campaignMapper.toInternalCampaign(
                    campaignsApi.getCampaign(campaignId, UUID.fromString(senderId), true)
            );
        } catch (HttpClientErrorException.NotFound ex) {
            throw new PnCampaignNotFoundException(
                    String.format("Campaign with id %s and senderId %s not found", campaignId, senderId)
            );
        }
    }
}
