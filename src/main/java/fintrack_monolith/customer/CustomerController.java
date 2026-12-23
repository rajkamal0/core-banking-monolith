package fintrack_monolith.customer;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fintrack_monolith.orchestrator.CustomerAccountOrchestrator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/customer")
@Tag(name = "Customers", description = "Customer onboarding, lookup, updates, and closure")
public class CustomerController {
	
	@Autowired
	CustomerService customerService;
	
	@Autowired
	CustomerAccountOrchestrator customerAccountOrchestrator;

	@GetMapping("/get/{customerID}")
	@Operation(summary = "Get customer details", description = "Fetches customer details by ID")
	public Customer getCustomerByCustId(@PathVariable String customerID) {
		return customerService.getCustomerByCustId(customerID);
	}
	
	@GetMapping("/get/all")
	@Operation(summary = "List customers", description = "Returns all customer records")
	public List<Customer> getAllCustomers(){
		return customerService.getAllCustomers();
	}
	
	@PostMapping("/create")
	@Operation(summary = "Create customer", description = "Creates a new customer record")
	public Customer createCustomer(@RequestBody Customer customerDetails) {
		return customerService.createCustomer(customerDetails);
	}
	
	@PutMapping("/update/{customerID}")
	@Operation(summary = "Update customer", description = "Updates details for an existing customer")
	public Customer updateCustomer(@PathVariable String customerID, @RequestBody Customer customerDetails) {
		return customerService.updateCustomer(customerID, customerDetails);
	}
	
	@PutMapping("/close/{customerID}")
	@Operation(summary = "Close customer", description = "Marks a customer profile as closed")
	public ResponseEntity<Void> closeCustomer(@PathVariable String customerID) {
		customerAccountOrchestrator.closeCustomer(customerID);
		return ResponseEntity.noContent().build();
	}
	
}
