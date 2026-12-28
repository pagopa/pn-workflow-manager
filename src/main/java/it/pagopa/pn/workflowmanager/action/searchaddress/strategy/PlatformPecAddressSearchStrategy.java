package it.pagopa.pn.workflowmanager.action.searchaddress.strategy;

import it.pagopa.pn.workflowmanager.action.searchaddress.AddressSearchContext;
import it.pagopa.pn.workflowmanager.action.searchaddress.dto.SourceChannelKey;
import it.pagopa.pn.workflowmanager.action.searchaddress.dto.SourceSearchOutcome;
import it.pagopa.pn.workflowmanager.action.searchaddress.mapper.AddressMapper;
import it.pagopa.pn.workflowmanager.dto.address.DigitalAddressSourceInt;
import it.pagopa.pn.workflowmanager.dto.address.InformalDigitalAddressInt;
import it.pagopa.pn.workflowmanager.dto.address.LegalDigitalAddressInt;
import it.pagopa.pn.workflowmanager.dto.ext.campaign.ChannelType;
import it.pagopa.pn.workflowmanager.service.AddressBookService;
import lombok.AllArgsConstructor;
import lombok.CustomLog;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Component
@AllArgsConstructor
@CustomLog
public class PlatformPecAddressSearchStrategy implements SyncAddressSearchStrategy {
    private final AddressBookService addressBookService;

    @Override
    public Set<SourceChannelKey> supportedKeys() {
        return new HashSet<>(Set.of(
                new SourceChannelKey(DigitalAddressSourceInt.PLATFORM, ChannelType.PEC)
        ));
    }

    @Override
    public SourceSearchOutcome search(AddressSearchContext context) {
        String recipientId = context.notification().getRecipients().get(context.recipientIndex()).getInternalId();
        String senderId = context.notification().getSender().getPaId();
        String cxId = context.notification().getRecipients().get(context.recipientIndex()).getRecipientType().getValue();
        boolean sercqEnabled = context.campaign().getDigitalAddressSearchConfiguration().isSercqEnabled();

        log.info("Starting PLATFORM PEC address search - iun={} recipientIndex={} senderId={} recipientId={}",
                context.notification().getIun(), context.recipientIndex(), senderId, recipientId);

        Boolean mandatoryConsentsAccepted = addressBookService.areMandatoryConsentsAccepted(recipientId, cxId);

        if (Boolean.FALSE.equals(mandatoryConsentsAccepted)) {
            log.info("TOS not accepted for PLATFORM PEC search - senderId={} recipientId={}", senderId, recipientId);
            return SourceSearchOutcome.tosNotAccepted(DigitalAddressSourceInt.PLATFORM);
        }

        return getPlatformAddresses(recipientId, senderId, mandatoryConsentsAccepted, sercqEnabled);
    }

    protected SourceSearchOutcome getPlatformAddresses(String recipientId, String senderId, Boolean mandatoryConsentsAccepted, boolean sercqEnabled) {
        Optional<LegalDigitalAddressInt> optLegalDigitalAddress = addressBookService.getPlatformAddresses(recipientId, senderId);

        log.info("GetLegalAddress OK - senderId={}", senderId);

        if (optLegalDigitalAddress.isEmpty()) {
            log.debug("PLATFORM PEC address not found - senderId={} recipientId={} consentsAccepted={}", senderId, recipientId, mandatoryConsentsAccepted);
            return SourceSearchOutcome.notFound(DigitalAddressSourceInt.PLATFORM, mandatoryConsentsAccepted);
        }

        return handleLegalAddress(optLegalDigitalAddress.get(), senderId, recipientId, mandatoryConsentsAccepted, sercqEnabled);
    }

    private SourceSearchOutcome handleLegalAddress(LegalDigitalAddressInt legalAddress, String senderId, String recipientId, Boolean mandatoryConsentsAccepted, boolean sercqEnabled) {
        return switch (legalAddress.getType()) {
            case PEC -> handlePecAddress(legalAddress, senderId, recipientId, mandatoryConsentsAccepted);
            case SERCQ -> handleSercqAddress(legalAddress, senderId, recipientId, mandatoryConsentsAccepted, sercqEnabled);
        };
    }

    private SourceSearchOutcome handleSercqAddress(LegalDigitalAddressInt legalAddress, String senderId, String recipientId, Boolean mandatoryConsentsAccepted, boolean sercqEnabled) {
        if (!sercqEnabled) {
            log.debug("PLATFORM SERCQ address ignored because SERCQ is disabled - senderId={} recipientId={}", senderId, recipientId);
            return SourceSearchOutcome.notFound(DigitalAddressSourceInt.PLATFORM, mandatoryConsentsAccepted);
        }

        return foundPlatformAddress(legalAddress, senderId, recipientId, mandatoryConsentsAccepted);
    }

    private SourceSearchOutcome handlePecAddress(LegalDigitalAddressInt legalAddress, String senderId, String recipientId, Boolean mandatoryConsentsAccepted) {
        return foundPlatformAddress(legalAddress, senderId, recipientId, mandatoryConsentsAccepted);
    }

    private SourceSearchOutcome foundPlatformAddress(LegalDigitalAddressInt legalAddress, String senderId, String recipientId, Boolean mandatoryConsentsAccepted) {
        InformalDigitalAddressInt informalAddress = AddressMapper.externalToInternal(legalAddress);

        log.info("PLATFORM {} address found - senderId={} recipientId={} type={} consentsAccepted={}", legalAddress.getType(), senderId, recipientId, informalAddress.getType(), mandatoryConsentsAccepted);

        return SourceSearchOutcome.found(DigitalAddressSourceInt.PLATFORM, informalAddress, mandatoryConsentsAccepted);
    }
}
