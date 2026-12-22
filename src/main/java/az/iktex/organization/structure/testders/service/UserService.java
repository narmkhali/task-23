package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.Passport;
import az.iktex.organization.structure.testders.entity.User;
import az.iktex.organization.structure.testders.enums.ErrorCode;
import az.iktex.organization.structure.testders.enums.Gender;
import az.iktex.organization.structure.testders.exception.AlreadyExistsException;
import az.iktex.organization.structure.testders.exception.NotFoundException;
import az.iktex.organization.structure.testders.mapper.PassportMapper;
import az.iktex.organization.structure.testders.mapper.UserMapper;
import az.iktex.organization.structure.testders.repository.PassportRepository;
import az.iktex.organization.structure.testders.repository.UserRepository;
import az.iktex.organization.structure.testders.request.PassportRequest;
import az.iktex.organization.structure.testders.request.UserRequest;
import az.iktex.organization.structure.testders.response.PassportResponse;
import az.iktex.organization.structure.testders.response.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PassportRepository passportRepository;
    private final UserMapper userMapper;
    private final PassportMapper passportMapper;

    @Transactional(propagation = Propagation.REQUIRED)
    public UserResponse create(UserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new AlreadyExistsException(ErrorCode.USER_EMAIL_EXISTS, request.email());
        }
        User user = userRepository.save(userMapper.toEntity(request));
        return userMapper.toResponse(user);
    }

    public UserResponse getById(Long id) {
        return userMapper.toResponse(findUser(id));
    }

    public UserResponse getByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException(ErrorCode.USER_NOT_FOUND, email));
        return userMapper.toResponse(user);
    }

    public List<UserResponse> getAll(Gender gender) {
        List<User> users = gender == null
                ? userRepository.findAllWithPassport()
                : userRepository.findAllByGender(gender);
        return userMapper.toResponseList(users);
    }

    public List<UserResponse> getAllWithoutPassport() {
        return userMapper.toResponseList(userRepository.findAllWithoutPassport());
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public UserResponse update(Long id, UserRequest request) {
        User user = findUser(id);
        if (userRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new AlreadyExistsException(ErrorCode.USER_EMAIL_USED, request.email());
        }
        // save() lazım deyil, user managed-dir və dəyişiklik commit-də bazaya yazılır
        userMapper.updateEntity(request, user);
        return userMapper.toResponse(user);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void delete(Long id) {
        userRepository.delete(findUser(id));
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public PassportResponse addPassport(Long userId, PassportRequest request) {
        User user = findUser(userId);
        if (user.getPassport() != null) {
            throw new AlreadyExistsException(ErrorCode.USER_PASSPORT_EXISTS, userId);
        }
        if (passportRepository.existsBySerialNumber(request.serialNumber())) {
            throw new AlreadyExistsException(ErrorCode.PASSPORT_SERIAL_EXISTS, request.serialNumber());
        }
        Passport passport = passportMapper.toEntity(request);
        user.setPassport(passport);
        // cascade commit-də işləyir, cavabda id lazım olduğu üçün burada save edirik
        passportRepository.save(passport);
        return passportMapper.toResponse(passport);
    }

    public PassportResponse getPassport(Long userId) {
        checkUserExists(userId);
        Passport passport = passportRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.PASSPORT_NOT_FOUND, userId));
        return passportMapper.toResponse(passport);
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void deletePassport(Long userId) {
        User user = findUser(userId);
        if (user.getPassport() == null) {
            throw new NotFoundException(ErrorCode.PASSPORT_NOT_FOUND, userId);
        }
        // orphanRemoval = true olduğu üçün passports cədvəlindən sətir silinir
        user.setPassport(null);
    }

    private User findUser(Long id) {
        return userRepository.findByIdWithPassport(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.USER_NOT_FOUND, id));
    }

    private void checkUserExists(Long id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException(ErrorCode.USER_NOT_FOUND, id);
        }
    }
}
