package it.pagopa.pn.workflowmanager.service.mapper;

import it.pagopa.pn.workflowmanager.dto.ext.campaign.*;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.CampaignStatus;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.DesiredFeedbackType;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.RecipientTypeInt;
import it.pagopa.pn.workflowmanager.generated.openapi.msclient.campaign.model.*;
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
    public CampaignInt toInternalCampaign(Campaign entity) {
        if (entity == null) {
            return null;
        }
        return CampaignInt.builder()
                .campaignId(entity.getCampaignId())
                .senderId(entity.getSenderId().toString())
                .title(entity.getTitle())
                .descriptionScope(entity.getDescriptionScope())
                .startDate(entity.getStartDate() != null ?
                        OffsetDateTime.ofInstant(entity.getStartDate(), ZoneId.of("UTC")) : null)
                .endDate(entity.getEndDate() != null ?
                        OffsetDateTime.ofInstant(entity.getEndDate(), ZoneId.of("UTC")) : null)
                .status(entity.getStatus() != null ?
                        CampaignStatus.valueOf(entity.getStatus().name()) : null)
                .senderContact(mapSenderContact(entity.getSenderContacts()))
                .ioInfo(IOInfoInt.builder()
                        .serviceId(entity.getIoInfo().getServiceId())
                        .serviceName(entity.getIoInfo().getServiceName())
                        .build())
                .taxonomyCode(entity.getTaxonomyCode())
                .workflow(mapDbWorkflow(entity.getWorkflow()))
                .build();
    }

    public CampaignInt toInternalCampaign(GetCampaign200Response campaign) {
        if (campaign == null) {
            return null;
        }
        Workflow workflow = campaign.getWorkflow();
        assert campaign.getIoInfo() != null;
        return CampaignInt.builder()
                .campaignId(campaign.getCampaignId())
                .senderId(campaign.getSenderId() != null ? campaign.getSenderId().toString() : null)
                .title(campaign.getTitle())
                .descriptionScope(campaign.getDescriptionScope())
                .startDate(campaign.getStartDate() != null ? OffsetDateTime.ofInstant(campaign.getStartDate(), ZoneId.of("UTC")) : null)
                .endDate(campaign.getEndDate() != null ? OffsetDateTime.ofInstant(campaign.getEndDate(), ZoneId.of("UTC")) : null)
                .status(campaign.getStatus() != null ? CampaignStatus.valueOf(campaign.getStatus().name()) : null)
                .senderContact(mapSenderContact(campaign.getSenderContacts()))
                .ioInfo(IOInfoInt.builder()
                        .serviceId(campaign.getIoInfo().getServiceId())
                        .serviceName(campaign.getIoInfo().getServiceName())
                        .build())
                .taxonomyCode(campaign.getTaxonomyCode())
                .workflow(mapWorkflow(workflow))
                .build();
    }

    private List<WorkflowInt> mapDbWorkflow(Workflow workflow) {
        if (workflow == null) {
            return null;
        }
        return workflow.getSteps().stream()
                .map(w -> WorkflowInt.builder()
                        .channel(w.getChannel() != null ?
                                it.pagopa.pn.workflowmanager.dto.ext.campaign.ChannelType.valueOf(w.getChannel().name()) : null)
                        .recipientType(w.getRecipientType() != null ?
                                w.getRecipientType().stream()
                                        .map(rt -> RecipientTypeInt.valueOf(rt.name()))
                                        .collect(Collectors.toSet()) : null)
                        .timeout(w.getTimeout() != null ? Duration.parse(w.getTimeout()) : null)
                        .sensitiveContent(w.getSensitiveContent())
                        .desiredFeedback(w.getDesiredFeedback() != null ?
                                w.getDesiredFeedback().stream()
                                        .map(df -> DesiredFeedbackType.valueOf(df.name()))
                                        .collect(Collectors.toSet()) : null)
                        .build())
                .collect(Collectors.toList());
    }

    private List<WorkflowInt> mapWorkflow(Workflow workflow) {
        if (workflow == null || workflow.getSteps() == null) {
            return null;
        }
        return workflow.getSteps().stream()
                .map(this::mapWorkflowStep)
                .collect(Collectors.toList());
    }

    private WorkflowInt mapWorkflowStep(WorkflowStep step) {
        return WorkflowInt.builder()
                .channel(step.getChannel() != null ?
                        it.pagopa.pn.workflowmanager.dto.ext.campaign.ChannelType.valueOf(step.getChannel().name()) : null)
                .recipientType(step.getRecipientType() != null ?
                        step.getRecipientType().stream()
                                .map(rt -> RecipientTypeInt.valueOf(rt.name()))
                                .collect(Collectors.toSet()) : null)
                .timeout(step.getTimeout() != null ? Duration.parse(step.getTimeout()) : null)
                .sensitiveContent(step.getSensitiveContent())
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

}
