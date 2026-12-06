
package esprit.canditature;

import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.entity.Candidature;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.service.CandidatureService;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mic3/candidature")
public class CandidatureRestApi {

    private final CandidatClient candidatClient;
    private final JobClient jobClient;
    private final CandidatureService candidatureService;

    public CandidatureRestApi(
            CandidatClient candidatClient,
            JobClient jobClient,
            CandidatureService candidatureService) {
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
        this.candidatureService = candidatureService;
    }

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello Im microservice 3!";
    }

    // Tests directs de communication OpenFeign

    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable Long id) {
        return candidatClient.findById(id);
    }

    @GetMapping("/job/{id}")
    public JobResponse getJob(@PathVariable Long id) {
        return jobClient.findById(id);
    }

    // 1. Ajouter une candidature

    @PostMapping({"", "/applications"})
    public ResponseEntity<CandidatureResponse> addCandidature(
            @RequestBody Candidature candidature) {

        CandidatureResponse response = candidatureService.add(candidature);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Récupérer toutes les candidatures avec filtres optionnels

    @GetMapping({"", "/applications"})
    public List<CandidatureResponse> getAllCandidatures(
            @RequestParam(required = false) Long candidateId,
            @RequestParam(required = false) Long jobId) {

        return candidatureService.getAll(candidateId, jobId);
    }

    // 3. Récupérer une candidature par son ID

    @GetMapping({"/{id}", "/applications/{id}"})
    public CandidatureResponse getCandidature(@PathVariable Long id) {
        return candidatureService.getById(id);
    }

    // 4. Modifier une candidature

    @PutMapping("/applications/{id}")
    public CandidatureResponse updateCandidature(
            @PathVariable Long id,
            @RequestBody Candidature candidature) {

        return candidatureService.update(id, candidature);
    }

    // 5. Supprimer une candidature

    @DeleteMapping({"/{id}", "/applications/{id}"})
    public ResponseEntity<Void> deleteCandidature(@PathVariable Long id) {

        candidatureService.delete(id);

        return ResponseEntity.noContent().build();
    }

    // Gestion des erreurs Feign

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<String> remoteNotFound(FeignException.NotFound e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Candidat ou job introuvable : " + e.getMessage());
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<String> remoteUnreadable(DecodeException e) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body("Réponse illisible : " + e.getMessage());
    }

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<String> remoteTimeout(RetryableException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Microservice distant indisponible : " + e.getMessage());
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<String> remoteUnavailable(FeignException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Erreur de communication avec CANDIDAT ou JOB : " + e.getMessage());
    }
}
