package tn.iit.stages.controller.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.iit.stages.config.OpenApiConfig;
import tn.iit.stages.dto.AuthRequest;
import tn.iit.stages.dto.AuthResponse;
import tn.iit.stages.dto.RegisterRequestDTO;
import tn.iit.stages.dto.UserInfoDTO;
import tn.iit.stages.entity.Utilisateur;
import tn.iit.stages.security.CustomUserDetails;
import tn.iit.stages.security.jwt.JwtService;
import tn.iit.stages.service.RegistrationService;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth")
public class AuthApiController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RegistrationService registrationService;

    public AuthApiController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            RegistrationService registrationService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    @Operation(summary = "Créer un compte Étudiant ou Enseignant et obtenir un token JWT")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequestDTO request) {
        Utilisateur saved = registrationService.register(
                request.email(),
                request.password(),
                request.role(),
                request.nom(),
                request.prenom(),
                request.matricule(),
                request.filiere(),
                request.niveau(),
                request.departement(),
                request.specialite());
        CustomUserDetails user = CustomUserDetails.from(saved);
        String token = jwtService.generateToken(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(token, jwtService.getExpirationMs(), toUserInfo(user)));
    }

    @PostMapping("/login")
    @Operation(summary = "Authentifier un utilisateur et obtenir un token JWT")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(new AuthResponse(token, jwtService.getExpirationMs(), toUserInfo(user)));
    }

    @GetMapping("/me")
    @Operation(summary = "Retourner le profil de l'utilisateur authentifié")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH_SCHEME)
    public ResponseEntity<UserInfoDTO> me(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(toUserInfo(user));
    }

    private UserInfoDTO toUserInfo(CustomUserDetails user) {
        return new UserInfoDTO(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getEtudiantId(),
                user.getEnseignantId());
    }
}
