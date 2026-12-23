package fintrack_monolith.transaction;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/transaction")
@Tag(name = "Transactions", description = "Deposits, withdrawals, transfers, reversals")
public class TransactionController {
	
	@Autowired
	TransactionService transactionService;
	
	@PostMapping("/deposit")
	@Operation(summary = "Deposit funds", description = "Records a deposit transaction")
	public Transaction deposit(@RequestBody Transaction transaction) {
		return transactionService.deposit(transaction);
	}
	
	@PostMapping("/withdrawal")
	@Operation(summary = "Withdraw funds", description = "Records a withdrawal transaction")
	public Transaction withdrawal(@RequestBody Transaction transaction) {
		return transactionService.withdrawal(transaction);
	}
	
	@PostMapping("/transfer")
	@Operation(summary = "Transfer funds", description = "Transfers funds between accounts")
	public Transaction transfer(@RequestBody Transaction transaction) {
		return transactionService.transfer(transaction);
	}
	
	@PostMapping("/reversal/{transactionID}")
	@Operation(summary = "Reverse transaction", description = "Reverses a previously recorded transaction")
	public Transaction reversal(@PathVariable String transactionID) {
		return transactionService.reversal(transactionID);
	}
	
	@GetMapping("/get/{transactionID}")
	@Operation(summary = "Get transaction details", description = "Fetches transaction details by ID")
	public Transaction getTransactionByTxnID (@PathVariable String transactionID) {
		return transactionService.getTransactionByTxnID(transactionID);
	}
	
}
