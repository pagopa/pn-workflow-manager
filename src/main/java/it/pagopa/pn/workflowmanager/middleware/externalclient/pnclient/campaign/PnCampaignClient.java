package it.pagopa.pn.workflowmanager.middleware.externalclient.pnclient.campaign;

import it.pagopa.pn.workflowmanager.dto.ext.campaign.CampaignInt;

public interface PnCampaignClient {
    String CLIENT_NAME = "PN_CAMPAIGN";
    String GET_CAMPAIGN = "GET CAMPAIGN";

    CampaignInt getCampaign(String campaignId, String senderId);
}
