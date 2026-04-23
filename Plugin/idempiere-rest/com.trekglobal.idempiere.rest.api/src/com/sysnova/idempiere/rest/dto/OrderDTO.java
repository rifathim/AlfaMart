package com.sysnova.idempiere.rest.dto;

import java.math.BigDecimal;
import java.util.List;

public class OrderDTO {
    public int AD_Org_ID;
    public int C_DocTypeTarget_ID;
    public int C_BPartner_ID;
    public String Description;

    public List<OrderLineDTO> lines;

    public static class OrderLineDTO {
        public int M_Product_ID;
        public BigDecimal QtyOrdered;
        public BigDecimal PriceActual;
    }
}