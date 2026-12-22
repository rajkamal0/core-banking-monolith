package fintrack_monolith.gl;

import java.math.BigDecimal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/gl")
@Tag(name = "General Ledger", description = "GL creation, closure, lookup, and balance checks")
public class GeneralLedgerController {
	
	private final GeneralLedgerService generalLedgerService;

	GeneralLedgerController(GeneralLedgerService generalLedgerService) {
		this.generalLedgerService = generalLedgerService;
	}

	@GetMapping("/checkbalance/{glNum}")
	@Operation(summary = "Check GL balance", description = "Returns the current balance for a GL")
	public BigDecimal fetchBalance(@PathVariable String glNum) {
		return generalLedgerService.fetchBalance(glNum);
	}
	
	@PostMapping("/create")
	@Operation(summary = "Create GL", description = "Creates a new general ledger")
	public GeneralLedger createGl(@RequestBody GeneralLedger GLDetails) {
		return generalLedgerService.createGl(GLDetails);
	}
	
	@PostMapping("/close/{glNum}")
	@Operation(summary = "Close GL", description = "Closes a general ledger")
	public ResponseEntity<Void> closeGl(@PathVariable String glNum) {
		generalLedgerService.closeGl(glNum);
		return ResponseEntity.noContent().build();
	}
	
	@GetMapping("/get/{glNum}")
	@Operation(summary = "Get GL details", description = "Fetches general ledger details")
	public GeneralLedger getGlByGlNum(@PathVariable String glNum) {
		return generalLedgerService.getGlByGlNum(glNum);
	}

}
