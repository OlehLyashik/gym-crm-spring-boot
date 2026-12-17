package com.epam.gym.controller;

import com.epam.gym.controller.AuthHeaderParser.AuthCredentials;
import com.epam.gym.dto.request.ActivateUserRequest;
import com.epam.gym.dto.request.TrainerRegistrationRequest;
import com.epam.gym.dto.request.UpdateTrainerProfileRequest;
import com.epam.gym.dto.response.*;
import com.epam.gym.exception.ValidationException;
import com.epam.gym.facade.TrainerFacade;
import com.epam.gym.security.Authenticated;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@SecurityRequirement(name = "basicAuth")
@RequestMapping("/api/v1/trainers")
@Tag(name = "Trainers", description = "Trainer registration, profile, and trainings management")
public class TrainerController {

    private final TrainerFacade trainerFacade;

    public TrainerController(TrainerFacade trainerFacade) {
        this.trainerFacade = trainerFacade;
    }

    @PostMapping
    @SecurityRequirements
    @Operation(summary = "Register Trainer", description = "Creates a new trainer profile and generates username and password")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Trainer registered successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "404", description = "Training type specialization not found")
    })
    public ResponseEntity<CredentialsResponse> registerTrainer(
            @Valid @RequestBody TrainerRegistrationRequest request
    ) {
        CredentialsResponse response = trainerFacade.createProfile(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get Trainer Profile", description = "Retrieves trainer profile details and assigned trainees")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication failed"),
            @ApiResponse(responseCode = "403", description = "Access forbidden"),
            @ApiResponse(responseCode = "404", description = "Trainer not found")
    })
    public ResponseEntity<TrainerProfileResponse> getTrainerProfile(
            @Authenticated AuthCredentials creds,
            @PathVariable("username") String username
    ) {
        return ResponseEntity.ok(trainerFacade.getByUsername(creds.username(), creds.password(), username));
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update Trainer Profile", description = "Updates trainer personal details and active status (specialization is read-only)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Authentication failed"),
            @ApiResponse(responseCode = "403", description = "Access forbidden")
    })
    public ResponseEntity<UpdateTrainerProfileResponse> updateTrainerProfile(
            @Authenticated AuthCredentials creds,
            @PathVariable("username") String username,
            @Valid @RequestBody UpdateTrainerProfileRequest request
    ) {
        if (!username.equals(request.username())) {
            throw new ValidationException("Path username and body username must match");
        }
        return ResponseEntity.ok(trainerFacade.updateProfile(creds.username(), creds.password(), request));
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get Trainer Trainings List", description = "Retrieves trainer trainings filtered by optional criteria")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trainings retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication failed"),
            @ApiResponse(responseCode = "403", description = "Access forbidden")
    })
    public ResponseEntity<List<TrainerTrainingResponse>> getTrainerTrainings(
            @Authenticated AuthCredentials creds,
            @PathVariable("username") String username,
            @RequestParam(value = "periodFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
            @RequestParam(value = "periodTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
            @RequestParam(value = "traineeName", required = false) String traineeName
    ) {
        return ResponseEntity.ok(
                trainerFacade.getTrainerTrainings(creds.username(), creds.password(), username, periodFrom, periodTo, traineeName)
        );
    }

    @PatchMapping("/{username}/status")
    @Operation(summary = "Activate/De-Activate Trainer", description = "Non-idempotent status toggle for trainer profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status changed"),
            @ApiResponse(responseCode = "400", description = "Already in target state or invalid request"),
            @ApiResponse(responseCode = "401", description = "Authentication failed"),
            @ApiResponse(responseCode = "403", description = "Access forbidden")
    })
    public ResponseEntity<Void> activateOrDeactivateTrainer(
            @Authenticated AuthCredentials creds,
            @PathVariable("username") String username,
            @Valid @RequestBody ActivateUserRequest request
    ) {
        if (!username.equals(request.username())) {
            throw new ValidationException("Path username and body username must match");
        }
        trainerFacade.activateOrDeactivate(creds.username(), creds.password(), username, request.isActive());
        return ResponseEntity.ok().build();
    }
}
