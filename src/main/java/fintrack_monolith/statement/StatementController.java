package fintrack_monolith.statement;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fintrack_monolith.statement.AccountStatementService.AccountStatement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/statement")
@Tag(name = "Statements", description = "Account statement history and running balances")
public class StatementController {
	
	private final AccountStatementService accountStatementService;

	public StatementController(AccountStatementService accountStatementService) {
	    this.accountStatementService = accountStatementService;
	}
	
	@GetMapping("/account/{accountNumber}")
	@Operation(summary = "Get account statement", description = "Returns transactions sorted by txnTime with running balances")
	public List<AccountStatement> generateAccStatement(@PathVariable String accountNumber){
		log.info("Inside generateAccStatement controller - " + accountNumber);
		return accountStatementService.generateAccStatement(accountNumber);
	}

}
