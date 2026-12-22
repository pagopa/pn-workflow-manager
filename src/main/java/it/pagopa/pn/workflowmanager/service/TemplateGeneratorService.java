package it.pagopa.pn.workflowmanager.service;

import it.pagopa.pn.workflowmanager.dto.ext.campaign.CampaignInt;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.NotificationInt;
import it.pagopa.pn.workflowmanager.dto.ext.delivery.notification.NotificationRecipientInt;

public interface TemplateGeneratorService {
    String generateIoMessageTemplate(NotificationInt notificationInt, NotificationRecipientInt notificationRecipientInt, CampaignInt campaign);
    String generatePecBodyTemplate(NotificationInt notificationInt, NotificationRecipientInt notificationRecipientInt, CampaignInt campaign);
    String generatePecSubjectTemplate(NotificationInt notificationInt, NotificationRecipientInt notificationRecipientInt);
    String generateEmailBodyTemplate(NotificationInt notificationInt, NotificationRecipientInt notificationRecipientInt, CampaignInt campaign);
    String generateEmailSubjectTemplate(NotificationInt notificationInt, NotificationRecipientInt notificationRecipientInt);
    byte[] generateCoverpageTemplate(NotificationInt notificationInt, NotificationRecipientInt notificationRecipientInt, CampaignInt campaign);
    String generateSmsTemplate(NotificationInt notificationInt, NotificationRecipientInt notificationRecipientInt);
    String generateCourtesyEmailBodyTemplate(NotificationInt notificationInt, NotificationRecipientInt notificationRecipientInt, CampaignInt campaign);
    String generateCourtesyEmailSubjectTemplate(NotificationInt notificationInt, NotificationRecipientInt notificationRecipientInt);
    String generateCourtesySmsTemplate(NotificationInt notificationInt, NotificationRecipientInt notificationRecipientInt);
}
