package it.pagopa.pn.workflowmanager.service.mapper;

import it.pagopa.pn.commons.db.campaign.entity.CampaignEntity;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.Campaign;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.CampaignStatus;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.DesiredFeedbackType;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.WorkFlowEntity;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.RecipientTypeInt;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.model.Contact;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.model.GetCampaign200Response;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.model.Workflow;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.model.WorkflowStep;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class CampaignMapper {
    public Campaign toInternalCampaign(CampaignEntity entity) {
        if (entity == null) {
            return null;
        }
        return Campaign.builder()
                .campaignId(entity.getCampaignId())
                .senderId(entity.getSenderId())
                .title(entity.getTitle())
                .descriptionScope(entity.getDescriptionScope())
                .startDate(entity.getStartDate() != null ?
                        OffsetDateTime.ofInstant(entity.getStartDate(), ZoneId.of("UTC")) : null)
                .endDate(entity.getEndDate() != null ?
                        OffsetDateTime.ofInstant(entity.getEndDate(), ZoneId.of("UTC")) : null)
                .status(entity.getStatus() != null ?
                        CampaignStatus.valueOf(entity.getStatus().name()) : null)
                .senderContact(entity.getSenderContact())
                .serviceId(entity.getServiceId())
                .serviceName(entity.getServiceName())
                .sensitiveContent(entity.getSensitiveContent())
                .stopOnViewed(entity.getStopOnViewed())
                .stopOnPaid(entity.getStopOnPaid())
                .taxonomyCode(entity.getTaxonomyCode())
                .workflow(mapDbWorkflow(entity.getWorkflow()))
                .build();
    }

    public Campaign toInternalCampaign(GetCampaign200Response campaign) {
        if (campaign == null) {
            return null;
        }
        Workflow workflow = campaign.getWorkflow();
        return Campaign.builder()
                .campaignId(campaign.getCampaignId())
                .senderId(campaign.getSenderId() != null ? campaign.getSenderId().toString() : null)
                .title(campaign.getTitle())
                .descriptionScope(campaign.getDescriptionScope())
                .startDate(campaign.getStartDate() != null ? OffsetDateTime.ofInstant(campaign.getStartDate(), ZoneId.of("UTC")) : null)
                .endDate(campaign.getEndDate() != null ? OffsetDateTime.ofInstant(campaign.getEndDate(), ZoneId.of("UTC")) : null)
                .status(campaign.getStatus() != null ? CampaignStatus.valueOf(campaign.getStatus().name()) : null)
                .senderContact(mapSenderContact(campaign.getSenderContacts()))
                .serviceId(campaign.getServiceId())
                .taxonomyCode(campaign.getTaxonomyCode())
                .stopOnViewed(workflow != null ? workflow.getStopOnViewed() : null)
                .stopOnPaid(workflow != null ? workflow.getStopOnPaid() : null)
                .sensitiveContent(mapSensitiveContent(workflow))
                .workflow(mapWorkflow(workflow))
                .build();
    }

    private List<WorkFlowEntity> mapDbWorkflow(List<it.pagopa.pn.commons.db.campaign.entity.WorkflowEntity> workflow) {
        if (workflow == null) {
            return null;
        }
        return workflow.stream()
                .map(w -> WorkFlowEntity.builder()
                        .channel(w.getChannel() != null ?
                                it.pagopa.pn.workflowmanager.dto.ext.campaign.ChannelType.valueOf(w.getChannel().name()) : null)
                        .recipientType(w.getRecipientType() != null ?
                                w.getRecipientType().stream()
                                        .map(rt -> RecipientTypeInt.valueOf(rt.name()))
                                        .collect(Collectors.toSet()) : null)
                        .timeout(w.getTimeout())
                        .includeAttachment(w.getIncludeAttachment())
                        .desiredFeedback(w.getDesiredFeedback() != null ?
                                w.getDesiredFeedback().stream()
                                        .map(df -> DesiredFeedbackType.valueOf(df.name()))
                                        .collect(Collectors.toSet()) : null)
                        .build())
                .collect(Collectors.toList());
    }

    private List<WorkFlowEntity> mapWorkflow(Workflow workflow) {
        if (workflow == null || workflow.getSteps() == null) {
            return null;
        }
        return workflow.getSteps().stream()
                .map(this::mapWorkflowStep)
                .collect(Collectors.toList());
    }

    private WorkFlowEntity mapWorkflowStep(WorkflowStep step) {
        return WorkFlowEntity.builder()
                .channel(step.getChannel() != null ?
                        it.pagopa.pn.workflowmanager.dto.ext.campaign.ChannelType.valueOf(step.getChannel().name()) : null)
                .recipientType(step.getRecipientType() != null ?
                        step.getRecipientType().stream()
                                .map(rt -> RecipientTypeInt.valueOf(rt.name()))
                                .collect(Collectors.toSet()) : null)
                .timeout(step.getTimeout() != null ? Duration.parse(step.getTimeout()) : null)
                .desiredFeedback(step.getDesiredFeedback() != null ?
                        step.getDesiredFeedback().stream()
                                .map(df -> DesiredFeedbackType.valueOf(df.name()))
                                .collect(Collectors.toSet()) : null)
                .build();
    }

    private String mapSenderContact(List<Contact> senderContacts) {
        if (senderContacts == null) {
            return null;
        }
        return senderContacts.stream()
                .flatMap(contact -> Stream.of(contact.getEmail(), contact.getPec(), contact.getPhone(), contact.getWeb()))
                .filter(Objects::nonNull)
                .filter(value -> !value.isBlank())
                .findFirst()
                .orElse(null);
    }

    private Boolean mapSensitiveContent(Workflow workflow) {
        if (workflow == null || workflow.getSteps() == null) {
            return null;
        }
        return workflow.getSteps().stream()
                .map(WorkflowStep::getSensitiveContent)
                .filter(Objects::nonNull)
                .reduce(false, Boolean::logicalOr);
    }
}
