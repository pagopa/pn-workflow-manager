package it.pagopa.pn.workflowmanager.service.impl;

import it.pagopa.pn.workflowmanager.dto.ext.campaign.Campaign;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.CampaignStatus;
import it.pagopa.pn.workflowmanager.exceptions.PnCampaignInvalidStatus;
import it.pagopa.pn.workflowmanager.middleware.externalclient.pnclient.campaign.PnCampaignClient;
import it.pagopa.pn.workflowmanager.service.CampaignService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@AllArgsConstructor
@Service
public class CampaignServiceImpl implements CampaignService {
    private final PnCampaignClient pnCampaignClient;

    @Override
    public Campaign getCampaignByCampaignIdAndSenderId(String campaignId, String senderId) {
        Campaign campaign = pnCampaignClient.getCampaign(campaignId, senderId);
        if (!CampaignStatus.IN_PROGRESS.equals(campaign.getStatus())) {
            throw new PnCampaignInvalidStatus(campaignId, campaign.getStatus());
        }
        return campaign;
    }
}
