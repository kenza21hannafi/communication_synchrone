
package esprit.canditature.service;

import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.entity.Candidature;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.CandidatureRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CandidatureService {

    private final CandidatureRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureService(
            CandidatureRepository repository,
            CandidatClient candidatClient,
            JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    // 1. Ajouter une candidature avec vérification des règles métier

    public CandidatureResponse add(Candidature candidature) {

        // Vérification des champs obligatoires
        if (candidature.getCandidateId() == null
                || candidature.getJobId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "candidateId et jobId sont obligatoires"
            );
        }

        if (candidature.getMotivation() == null
                || candidature.getMotivation().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La motivation est obligatoire"
            );
        }

        // Vérification de la date
        if (candidature.getApplicationDate() == null) {
            candidature.setApplicationDate(LocalDate.now());
        }

        if (candidature.getApplicationDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La date de candidature ne peut pas être dans le futur"
            );
        }

        // Règle 1 : le candidat doit exister
        Candidate candidate =
                candidatClient.findById(candidature.getCandidateId());

        // Règle 2 : le job doit exister
        JobResponse job =
                jobClient.findById(candidature.getJobId());

        // Règle 3 : le job doit être disponible
        if (!job.available()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce job n'est plus disponible"
            );
        }

        // Règle 4 : éviter les candidatures en double
        if (repository.existsByCandidateIdAndJobId(
                candidature.getCandidateId(),
                candidature.getJobId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce candidat a déjà postulé à ce job"
            );
        }

        Candidature saved = repository.save(candidature);

        return new CandidatureResponse(
                saved.getId(),
                saved.getMotivation(),
                saved.getApplicationDate(),
                candidate,
                job
        );
    }

    // 2. Récupérer une candidature avec ses données distantes

    @Transactional(readOnly = true)
    public CandidatureResponse getById(Long id) {

        Candidature candidature = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"
                ));

        return toResponse(candidature);
    }

    // 3. Récupérer toutes les candidatures avec filtres optionnels

    @Transactional(readOnly = true)
    public List<CandidatureResponse> getAll(
            Long candidateId,
            Long jobId) {

        List<Candidature> candidatures;

        if (candidateId != null && jobId != null) {
            candidatures = repository
                    .findByCandidateIdAndJobId(candidateId, jobId);

        } else if (candidateId != null) {
            candidatures = repository.findByCandidateId(candidateId);

        } else if (jobId != null) {
            candidatures = repository.findByJobId(jobId);

        } else {
            candidatures = repository.findAll();
        }

        return candidatures.stream()
                .map(this::toResponse)
                .toList();
    }

    // 4. Modifier une candidature

    public CandidatureResponse update(
            Long id,
            Candidature updatedCandidature) {

        Candidature existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"
                ));

        if (updatedCandidature.getMotivation() == null
                || updatedCandidature.getMotivation().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La motivation est obligatoire"
            );
        }

        LocalDate newDate = updatedCandidature.getApplicationDate();

        if (newDate != null && newDate.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La date de candidature ne peut pas être dans le futur"
            );
        }

        existing.setMotivation(updatedCandidature.getMotivation());

        if (newDate != null) {
            existing.setApplicationDate(newDate);
        }

        Candidature saved = repository.save(existing);

        return toResponse(saved);
    }

    // 5. Supprimer une candidature

    public void delete(Long id) {

        Candidature candidature = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Candidature introuvable"
                ));

        repository.delete(candidature);
    }

    // Enrichissement avec CANDIDAT et JOB via OpenFeign

    private CandidatureResponse toResponse(Candidature candidature) {

        Candidate candidate =
                candidatClient.findById(candidature.getCandidateId());

        JobResponse job =
                jobClient.findById(candidature.getJobId());

        return new CandidatureResponse(
                candidature.getId(),
                candidature.getMotivation(),
                candidature.getApplicationDate(),
                candidate,
                job
        );
    }
}
