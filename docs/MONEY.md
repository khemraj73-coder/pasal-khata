# Money rules
Store amounts as integer paisa Long. Parse rupees with BigDecimal and reject fractions beyond two decimals. Never use Float/Double for money. Customer CREDIT_GIVEN increases receivable; PAYMENT_RECEIVED decreases it. Supplier CREDIT_RECEIVED increases payable; PAYMENT_MADE decreases it. Soft-deleted entries are excluded. Totals use checked arithmetic.
