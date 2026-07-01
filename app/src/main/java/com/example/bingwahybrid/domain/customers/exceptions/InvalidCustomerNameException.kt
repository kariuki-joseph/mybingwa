package com.example.bingwahybrid.domain.customers.exceptions

class InvalidCustomerNameException(customerName: String) :
    Exception("Invalid customer name $customerName")