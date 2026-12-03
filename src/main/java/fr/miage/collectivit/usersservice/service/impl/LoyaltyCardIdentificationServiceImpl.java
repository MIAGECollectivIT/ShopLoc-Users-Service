package fr.miage.collectivit.usersservice.service.impl;

import fr.miage.collectivit.usersservice.dto.CustomerIdentificationResponse;
import fr.miage.collectivit.usersservice.entity.User;
import fr.miage.collectivit.usersservice.exception.UserNotFoundException;
import fr.miage.collectivit.usersservice.repository.ClientRepository;
import fr.miage.collectivit.usersservice.repository.UserRepository;
import fr.miage.collectivit.usersservice.service.LoyaltyCardIdentificationService;
import fr.miage.collectivit.usersservice.util.DataMaskingUtils;
import java.time.ZoneOffset;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Default implementation of loyalty card identification service with data masking. */
@Service
@RequiredArgsConstructor
public class LoyaltyCardIdentificationServiceImpl implements LoyaltyCardIdentificationService {

  private static final Pattern CLIENT_CODE_PATTERN = Pattern.compile("^[a-zA-Z0-9]{7}$");

  private final ClientRepository clientRepository;
  private final UserRepository userRepository;

  @Override
  @Transactional(readOnly = true)
  public CustomerIdentificationResponse identifyByCardNumber(String cardNumber) {
    if (cardNumber == null || !CLIENT_CODE_PATTERN.matcher(cardNumber.trim()).matches()) {
      throw new IllegalArgumentException(
          "Invalid client code format: expected exactly 7 alphanumeric characters");
    }

    String normalizedCode = cardNumber.trim();
    User customer =
        clientRepository
            .findByClientCodeIgnoreCase(normalizedCode)
            .<User>map(c -> c)
            .or(() -> userRepository.findByPreservedClientCodeIgnoreCase(normalizedCode))
            .orElseThrow(
                () ->
                    new UserNotFoundException(
                        "User not found with loyalty card: " + normalizedCode));

    Integer memberSinceYear =
        customer.getCreatedAt() != null
            ? customer.getCreatedAt().atZone(ZoneOffset.UTC).getYear()
            : null;

    return CustomerIdentificationResponse.builder()
        .publicId(customer.getPublicId())
        .clientCode(customer.getClientCode())
        .firstName(customer.getFirstName())
        .lastNameMasked(DataMaskingUtils.maskLastName(customer.getLastName()))
        .emailMasked(DataMaskingUtils.maskEmail(customer.getEmail()))
        .recognized(true)
        .memberSinceYear(memberSinceYear)
        .build();
  }
}
