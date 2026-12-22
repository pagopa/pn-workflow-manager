package it.pagopa.pn.workflowmanager.service;

import it.pagopa.pn.workflowmanager.dto.ext.campaign.CampaignInt;

public interface CampaignService {
    CampaignInt getCampaignByCampaignIdAndSenderId(String campaignId, String senderId);
}
