package it.pagopa.pn.workflowmanager.service.impl;

import it.pagopa.pn.workflowmanager.exceptions.PnCampaignNotFoundException;
import it.pagopa.pn.workflowmanager.exceptions.PnCampaignStatisticsNotFoundException;
import it.pagopa.pn.workflowmanager.generated.openapi.server.v1.dto.CampaignStatisticsResponse;
import it.pagopa.pn.workflowmanager.middleware.dao.dynamo.CampaignStatisticsEntityDao;
import it.pagopa.pn.workflowmanager.middleware.dao.dynamo.entity.CampaignStatisticsEntity;
import it.pagopa.pn.workflowmanager.middleware.dao.dynamo.mapper.EntityToDtoCampaignStatisticsMapper;
import it.pagopa.pn.workflowmanager.middleware.externalclient.pnclient.campaign.PnCampaignClient;
import it.pagopa.pn.workflowmanager.service.CampaignStatisticsService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class CampaignStatisticsServiceImpl implements CampaignStatisticsService {

    private final CampaignStatisticsEntityDao campaignStatisticsEntityDao;
    private final PnCampaignClient pnCampaignClient;

    @Override
    public CampaignStatisticsResponse getCampaignStatistics(
            String xPagopaPnCxId, String campaignId) {

        log.debug("getCampaignStatistics for campaignId={}", campaignId);

        CampaignStatisticsEntity entity = campaignStatisticsEntityDao
                .get(xPagopaPnCxId, campaignId)
                .orElseThrow(() -> {
                    try {
                        pnCampaignClient.getCampaign(campaignId, xPagopaPnCxId);
                    } catch (PnCampaignNotFoundException ex) {
                        log.warn("Campaign not found for campaignId={} senderId={}",
                                campaignId, xPagopaPnCxId);
                        return ex;
                    }

                    log.warn("Statistics not found for campaignId={} senderId={}",
                            campaignId, xPagopaPnCxId);
                    return new PnCampaignStatisticsNotFoundException(
                            "Statistics not found for campaign with id: " + campaignId);
                });

        return EntityToDtoCampaignStatisticsMapper.entityToDto(entity);
    }
}
