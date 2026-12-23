package fintrack_monolith.transaction;

import fintrack_monolith.account.AccountRepository;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fintrack_monolith.account.AccountService;
import fintrack_monolith.exception.CannotReverseTransactionException;
import fintrack_monolith.exception.IncorrectTransactionTypeException;
import fintrack_monolith.exception.ResourceNotFoundException;
import fintrack_monolith.gl.GeneralLedgerService;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class TransactionService {
	
	private final AccountRepository accountRepository;
	// Constructor injection
	private final TransactionRepository transactionRepository;
	private final AccountService accountService;
	private final GeneralLedgerService generalLedgerService;
	
	public TransactionService(TransactionRepository transactionRepository, 
		   AccountService accountService,
		   GeneralLedgerService generalLedgerService, AccountRepository accountRepository) {
		
		this.transactionRepository = transactionRepository;
		this.accountService = accountService;
		this.generalLedgerService = generalLedgerService;
		this.accountRepository = accountRepository;
	};
	//
	

	private Transaction saveTransaction(String debitAcc, String creditAcc, BigDecimal amount,
										Character txnType, String txnCcy, BigDecimal drUpdBal, BigDecimal crUpdBal) {
		
		// if transactionType is W --> toAccount should be cust_ac and fromAccount should be GL
		// if transactionType is D --> toAccount should be GL and fromAccount should be cust_ac
		// if transactionType is T --> toAccount & fromAccounts are provided in parameters
		// if transactionType is R --> do a transfer but it is a reversal entry.
		log.info("Inside saveTransaction");
		Transaction tx = new Transaction();
		
//		Integer nextTxnSeq = transactionRepository.getNextAccountSequence();
//		tx.assignTxnId(nextTxnSeq);
		tx.setDebitAccount(debitAcc);
		tx.setCreditAccount(creditAcc);
		tx.setAmount(amount);
		tx.setTxnType(txnType);
		tx.setCcyCode(txnCcy);
		tx.setDrUpdBal(drUpdBal);
		tx.setCrUpdBal(crUpdBal);
		log.info("returning from saveTransaction");
		return transactionRepository.save(tx);
	}
	
	@Transactional
	public Transaction deposit(Transaction transaction) {
		
		// transaction starts
		log.info("Inside deposit");
		BigDecimal upd_d_bal = generalLedgerService.debitAssetGL(transaction.getDebitAccount(), transaction.getAmount(), transaction.getCcyCode());
		//debit done
		BigDecimal upd_c_bal = accountService.credit(transaction.getCreditAccount(), transaction.getAmount(), transaction.getCcyCode());
		//credit done
		
		log.info("returning from deposit");
		return saveTransaction(transaction.getDebitAccount(), transaction.getCreditAccount(),
							   transaction.getAmount(), 'D', transaction.getCcyCode(), upd_d_bal, upd_c_bal);		
	}

	@Transactional
	public Transaction withdrawal(Transaction transaction) {
		log.info("Inside withdrawal");
		BigDecimal upd_d_bal = accountService.debit(transaction.getDebitAccount(), transaction.getAmount(), transaction.getCcyCode());
		BigDecimal upd_c_bal = generalLedgerService.creditAssetGL(transaction.getCreditAccount(), transaction.getAmount(), transaction.getCcyCode());
		
		log.info("returning from withdrawal");
		return saveTransaction(transaction.getDebitAccount(), transaction.getCreditAccount(),
							   transaction.getAmount(), 'W', transaction.getCcyCode(), upd_d_bal, upd_c_bal);				
	}

	@Transactional
	public Transaction transfer(Transaction transaction) {
		
		log.info("Inside transfer");
		BigDecimal upd_d_bal = accountService.debit(transaction.getDebitAccount(), transaction.getAmount(), transaction.getCcyCode());
		BigDecimal upd_c_bal = accountService.credit(transaction.getCreditAccount(), transaction.getAmount(), transaction.getCcyCode());
		log.info("returning from transfer");
		return saveTransaction(transaction.getDebitAccount(), transaction.getCreditAccount(),
				   transaction.getAmount(), 'T', transaction.getCcyCode(), upd_d_bal, upd_c_bal);	
	}

	@Transactional
	public Transaction reversal(String transactionID) {
		
		log.info("Inside reversal");
		Transaction originalTransaction = getTransactionByTxnID(transactionID);
		
		if (originalTransaction.getTxnType()=='R'){
			throw new CannotReverseTransactionException("Cannot reverse a reversed transaction " + transactionID);
		}
		
	    char originalType = originalTransaction.getTxnType();
	    
	    BigDecimal upd_d_bal;
	    BigDecimal upd_c_bal;
	    
	    if (originalType == 'D') { 
	    	upd_d_bal = accountService.debit(originalTransaction.getCreditAccount(), originalTransaction.getAmount(), originalTransaction.getCcyCode());
	    	upd_c_bal = generalLedgerService.creditAssetGL(originalTransaction.getDebitAccount(), originalTransaction.getAmount(), originalTransaction.getCcyCode());
	        
	    } else if (originalType == 'W') { 
	    	upd_d_bal = generalLedgerService.debitAssetGL(originalTransaction.getCreditAccount(), originalTransaction.getAmount(), originalTransaction.getCcyCode());
	    	upd_c_bal = accountService.credit(originalTransaction.getDebitAccount(), originalTransaction.getAmount(), originalTransaction.getCcyCode());
	        
	    } else if (originalType == 'T') { 
	    	upd_d_bal = accountService.debit(originalTransaction.getCreditAccount(), originalTransaction.getAmount(), originalTransaction.getCcyCode());
	    	upd_c_bal = accountService.credit(originalTransaction.getDebitAccount(), originalTransaction.getAmount(), originalTransaction.getCcyCode());
	    }
	    else {
	    	throw new IncorrectTransactionTypeException("Incorrect transaction type: " + originalType);
	    }
	    
	    log.info("returning from reversal");
		return saveTransaction(originalTransaction.getCreditAccount(), originalTransaction.getDebitAccount(),
							   originalTransaction.getAmount(), 'R', originalTransaction.getCcyCode(), upd_d_bal, upd_c_bal);
		
	}
	
	@Transactional(readOnly = true)
	public Transaction getTransactionByTxnID (String transactionID) {		
		log.info("Inside getTransactionByTxnID");
		return transactionRepository.findByTxnID(transactionID).orElseThrow(
				() -> new ResourceNotFoundException("Transaction " + transactionID + " not found"));

	}
	
	public List<Transaction> getTransactionsByAcc (String accountNumber) {
		log.info("Inside getTransactionsByAcc for " + accountNumber);
		
		if(!accountRepository.existsByAccountNum(accountNumber)) {
			throw new ResourceNotFoundException("Account " + accountNumber + " not found");
		}
		
		return transactionRepository.findByAccountNumber(accountNumber);
	}

}
