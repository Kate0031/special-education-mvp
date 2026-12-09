package com.specialed.assistant.api.profile;

import com.specialed.assistant.auth.CurrentUserId;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.specialed.assistant.api.profile.ProfileModels.*;

@RestController
@RequestMapping("/me")
public class ProfileController {
    private final ProfileService service;
    private static final ObjectMapper mapper = new ObjectMapper();

    public ProfileController(ProfileService service) { this.service = service; }

    @GetMapping
    public MyProfile getProfile(@CurrentUserId Long userId) { return service.getProfile(userId); }

    @GetMapping("/students")
    public List<StudentListItem> listStudents(@CurrentUserId Long userId) { return service.listStudents(userId); }

    @PutMapping("/current-student")
    public StudentSummary updateCurrentStudent(@CurrentUserId Long userId, @Valid @RequestBody UpdateCurrentStudentRequest r) {
        return service.updateCurrentStudent(userId, r.studentId());
    }

    @GetMapping("/students/{studentId}")
    public StudentDetail getStudent(@CurrentUserId Long userId, @PathVariable Long studentId) {
        return service.getStudentDetail(userId, studentId);
    }

    @PutMapping("/students/{studentId}")
    public StudentDetail updateStudent(@CurrentUserId Long userId, @PathVariable Long studentId, @RequestBody JsonNode body) {
        return service.updateStudent(userId, studentId, studentFields(body, false));
    }

    @PostMapping("/students")
    public StudentSummary createStudent(@CurrentUserId Long userId, @RequestBody JsonNode body) {
        var confirmed = body.path("guardianConsentConfirmed");
        return service.createStudent(userId, studentFields(body, true), confirmed.isBoolean() && confirmed.asBoolean());
    }

    @PostMapping("/students/{studentId}/guardian-consent")
    public StudentDetail confirmGuardianConsent(@CurrentUserId Long userId, @PathVariable Long studentId) {
        return service.confirmGuardianConsent(userId, studentId);
    }

    @PostMapping("/students/{studentId}/deletion-request")
    public StudentDetail requestStudentDeletion(@CurrentUserId Long userId, @PathVariable Long studentId) {
        return service.requestStudentDeletion(userId, studentId);
    }

    private UpdateStudentRequest studentFields(JsonNode body, boolean creating) {
        if (!body.isObject()) throw new IllegalArgumentException("学生档案必须为对象");
        if (creating || body.has("name")) StudentInput.requireText(body, "name", 64);
        StudentInput.validateAge(body.get("age"), false);
        StudentInput.validateGender(body.get("gender"), false);
        try {
            return mapper.treeToValue(body, UpdateStudentRequest.class);
        } catch (JacksonException e) {
            throw new IllegalArgumentException("学生档案格式不正确");
        }
    }

    @PutMapping("/profile")
    public void updateProfile(@CurrentUserId Long userId, @RequestBody String raw) throws Exception {
        service.updateProfile(userId, mapper.readValue(raw, UpdateProfileRequest.class));
    }
}
