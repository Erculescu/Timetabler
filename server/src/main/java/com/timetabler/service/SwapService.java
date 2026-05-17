package com.timetabler.service;

import com.timetabler.model.*;
import com.timetabler.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SwapService {

        private final CerereSwapRepository cerereSwapRepository;
        private final CerereRepository cerereRepository;
        private final CadruDidacticRepository cadruDidacticRepository;

        public List<CerereSwap> getAllSwaps() {
                return cerereSwapRepository.findAll();
        }

        public CerereSwap createSwapRequest(Long fromRequestId, Long toRequestId) {
                Cerere from = cerereRepository.findById(fromRequestId)
                                .orElseThrow(() -> new RuntimeException("Source request not found"));
                Cerere to = cerereRepository.findById(toRequestId)
                                .orElseThrow(() -> new RuntimeException("Target request not found"));

                CerereSwap swap = CerereSwap.builder()
                                .fromSolicitare(from)
                                .toSolicitare(to)
                                .statusSwap(StatusSwap.PENDING)
                                .build();

                return cerereSwapRepository.save(swap);
        }

        public CerereSwap approveSwap(Long swapId) {
                CerereSwap swap = cerereSwapRepository.findById(swapId)
                                .orElseThrow(() -> new RuntimeException("Swap request not found"));

                swap.setStatusSwap(StatusSwap.APPROVED);

                Cerere c1 = swap.getFromSolicitare();
                Cerere c2 = swap.getToSolicitare();

                Long tempSala = c1.getIdSala();
                String tempSlot = c1.getTimeslot();

                c1.setIdSala(c2.getIdSala());
                c1.setTimeslot(c2.getTimeslot());

                c2.setIdSala(tempSala);
                c2.setTimeslot(tempSlot);

                cerereRepository.save(c1);
                cerereRepository.save(c2);

                return cerereSwapRepository.save(swap);
        }

        public CerereSwap rejectSwap(Long swapId) {
                CerereSwap swap = cerereSwapRepository.findById(swapId)
                                .orElseThrow(() -> new RuntimeException("Swap request not found"));
                swap.setStatusSwap(StatusSwap.REJECTED);
                return cerereSwapRepository.save(swap);
        }

        public List<CerereSwap> getIncomingSwaps(String username) {
                return cadruDidacticRepository.findByUser_Username(username)
                                .map(prof -> {
                                        return cerereSwapRepository.findAll().stream()
                                                        .filter(swap -> swap.getToSolicitare() != null &&
                                                                        swap.getToSolicitare()
                                                                                        .getIdCadruDidactic() != null
                                                                        &&
                                                                        swap.getToSolicitare().getIdCadruDidactic()
                                                                                        .equals(prof.getId()))
                                                        .toList();
                                })
                                .orElse(List.of());
        }

        public CerereSwap acceptSwapByProfessor(Long swapId) {
                CerereSwap swap = cerereSwapRepository.findById(swapId)
                                .orElseThrow(() -> new RuntimeException("Swap request not found"));

                swap.setStatusSwap(StatusSwap.ACCEPTED_BY_PEER);
                // If accepted by peer, it might need final approval from admin or secretary,
                // or effectively become APPROVED if that's the workflow.
                // Based on previous code, it just sets status.
                // For this task, "accept" usually means the peer agrees.
                // If we want it to automatically happen, we call approveSwap here?
                // The prompt says "Accept and Schedule" for Requests.
                // For Swaps, "Accept" usually implies the other party agrees.
                // Let's assume it still needs secretary approval or maybe it's auto-done?
                // Let's stick to previous logic: just update status.
                // BUT, if the user "Accepts", maybe we should execute the swap immediately if
                // no one else is involved?
                // The prompt says "when I press request swap...".
                // The previous code had "ACCEPTED_BY_PEER".
                // Let's keep it as is, but if the requirement implies immediate effect, we
                // might need to change.
                // For now, I will just return the saved swap with new status.
                return cerereSwapRepository.save(swap);
        }
}
