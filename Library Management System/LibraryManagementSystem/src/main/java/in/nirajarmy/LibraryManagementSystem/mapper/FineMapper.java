package in.nirajarmy.LibraryManagementSystem.mapper;


import in.nirajarmy.LibraryManagementSystem.model.Fine;
import in.nirajarmy.LibraryManagementSystem.payload.dto.FineDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FineMapper {

    public FineDTO toDTO (Fine fine) {

        if (fine == null) {

            return null;
        }


        FineDTO fineDTO = new FineDTO();

        fineDTO.setId(fine.getId());

        // Book loan information
        if (fine.getBookLoan() != null) {

            fineDTO.setBookLoanId(fine.getBookLoan().getId());

            if (fine.getBookLoan().getBook() != null) {

                fineDTO.setBookTitle(fine.getBookLoan().getBook().getTitle());
                fineDTO.setBookIsbn(fine.getBookLoan().getBook().getIsbn());
            }
        }

        // user information
        if (fine.getUser() != null) {

            fineDTO.setUserId(fine.getUser().getId());
            fineDTO.setUserEmail(fine.getUser().getEmail());
            fineDTO.setUserName(fine.getUser().getFullName());
        }

        fineDTO.setAmount(fine.getAmount());
        fineDTO.setType(fine.getType());
        fineDTO.setStatus(fine.getStatus());
        fineDTO.setReason(fine.getReason());
        fineDTO.setNotes(fine.getNotes());

        // waiver information
        if (fine.getWaivedBy() != null) {

            fineDTO.setWaivedByUserId(fine.getWaivedBy().getId());
            fineDTO.setWaivedByUserName(fine.getWaivedBy().getFullName());
        }

        fineDTO.setWaivedAt(fine.getWaivedAt());
        fineDTO.setWaiverReason(fine.getWaiverReason());

        // payment information
        fineDTO.setPaidAt(fine.getPaidAt());
        if (fine.getProcessedBy() != null) {

            fineDTO.setProcessedByUserId(fine.getProcessedBy().getId());
            fineDTO.setProcessedByUserName(fine.getProcessedBy().getFullName());
        }

        fineDTO.setTransactionId(fine.getTransactionId());

        fineDTO.setCreatedAt(fine.getCreatedAt());

        fineDTO.setUpdatedAt(fine.getUpdatedAt());

        return fineDTO;
    }
}
