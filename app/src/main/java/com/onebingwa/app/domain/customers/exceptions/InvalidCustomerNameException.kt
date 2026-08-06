package com.onebingwa.app.domain.customers.exceptions

class InvalidCustomerNameException(customerName: String) :
    Exception("Invalid customer name $customerName")