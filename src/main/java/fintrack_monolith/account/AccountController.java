package fintrack_monolith.account;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/account")
@Tag(name = "Accounts", description = "Account lifecycle, balance checks, and direct debit/credit operations")
public class AccountController {
	
	@Autowired
	AccountService accountService;
	
	@PostMapping("/create")
	@Operation(summary = "Create account", description = "Opens a new account")
	public Account createAccount(@RequestBody Account accountDetails) {
		return accountService.createAccount(accountDetails);
	}
	
	@PutMapping("/close/{accountNum}")
	@Operation(summary = "Close account", description = "Closes an active account")
	public ResponseEntity<Void> closeAccount(@PathVariable String accountNum) {
		accountService.closeAccount(accountNum);
		return ResponseEntity.noContent().build();
	}
	
	@GetMapping("/checkbalance/{accountNum}")
	@Operation(summary = "Check balance", description = "Returns the current balance for an account")
	public BigDecimal fetchBalance(@PathVariable String accountNum) {
		return accountService.fetchBalance(accountNum);
	}
	
	@PutMapping("/debit/{accountNum}")
	@Operation(summary = "Debit account", description = "Debits an amount from the specified account")
	public BigDecimal debit(@PathVariable String accountNum, BigDecimal amount, String ccyCode) {
		return accountService.debit(accountNum, amount, ccyCode);
	}
	
	@PutMapping("/credit/{accountNum}")
	@Operation(summary = "Credit account", description = "Credits an amount to the specified account")
	public BigDecimal credit(@PathVariable String accountNum, BigDecimal amount, String ccyCode) {
		return accountService.credit(accountNum, amount, ccyCode);
	}
	
	@GetMapping("/get/{accountNum}")
	@Operation(summary = "Get account details", description = "Fetches account details by account number")
	public Account getAccountByAccountNum(@PathVariable String accountNum) {
		return accountService.getAccountByAccountNum(accountNum);
	}
}
