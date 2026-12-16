package it.pagopa.pn.workflowmanager.middleware.externalclient.pnclient.campaign;

import it.pagopa.pn.workflowmanager.dto.ext.campaign.Campaign;

public interface PnCampaignClient {
    String CLIENT_NAME = "PN_CAMPAIGN";
    String GET_CAMPAIGN = "GET CAMPAIGN";

    Campaign getCampaign(String campaignId, String senderId);
}
