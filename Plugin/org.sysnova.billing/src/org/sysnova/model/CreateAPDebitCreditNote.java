package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.*;

public class CreateAPDebitCreditNote {
	
	public int CreateAPDebitCreditNote(int invID,String desc,ArrayList lineList,String PORef,boolean isSoTRx
			,int docType_ID,String trxName,Timestamp DateTrx,int C_Order_ID)
	{
		Boolean IsCommit=true;
		String info="";
		MInvoice inv=new MInvoice(Env.getCtx(),invID,trxName);

		//int C_DocType_ID = getInv_DocType();
		//Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");

		MInvoice invoice = new MInvoice (Env.getCtx(), 0,trxName);
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);
		invoice.setC_DocType_ID(docType_ID);
		invoice.setC_DocTypeTarget_ID(docType_ID);
		invoice.setIsSOTrx(false);
		invoice.setPOReference(PORef); //==="BillCheck:"+billCheck.getT_Bill_Checking_ID()
		invoice.setDescription(desc); //ptype+" Deduction for Bill : "+billCheck.getBill_Number()

		if( C_Order_ID > 0){
			MOrder ordr=new MOrder (Env.getCtx(),inv.getC_Order_ID(),trxName );			
			invoice.setAD_Org_ID(inv.getAD_Org_ID());
			invoice.setC_BPartner_ID(inv.getC_BPartner_ID()); 
			invoice.setM_PriceList_ID(ordr.getM_PriceList_ID());
			 if(ordr.getC_DocType_ID()>0){
				 MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
				if (dt.getName().equals("L/C Purchase Order")){
					invoice.setDescription("PO DocNo : "+ordr.getDocumentNo());
				}
				else {
					 invoice.setC_Order_ID(inv.getC_Order_ID());
				 }
			 }			
		}
		else{			
			invoice.setAD_Org_ID(inv.getAD_Org_ID());
			invoice.setC_BPartner_ID(inv.getC_BPartner_ID());
			invoice.setM_PriceList_ID(inv.getM_PriceList_ID());
		}
		
		if (!invoice.save()){
			info=info+" Can not save Invoice.";
			IsCommit=false;
		}
		else{
			info=info+" Credit Memo Invoice : "+ invoice.getDocumentNo();
			
			for(int i=0;i<lineList.size();i++) {
				Vector line1=(Vector)lineList.get(i);
				int p_C_InvoiceLine_ID = (Integer)line1.get(0);
				int service_prodID = (Integer)line1.get(1);
	        	BigDecimal amount = (BigDecimal)line1.get(2);
				
	        	MInvoiceLine invoiceline = new MInvoiceLine (invoice);
				
				invoiceline.setM_Product_ID(service_prodID);  
				invoiceline.setQtyInvoiced(Env.ONE);
				invoiceline.setQtyEntered(Env.ONE);
				invoiceline.setPriceActual(amount);
				invoiceline.setPriceEntered(amount);
				invoiceline.setPriceLimit(amount);
//				invoiceline.setTDSexempted(true); 
//				invoiceline.setVDSexempted(true); 
//				invoiceline.setactual_invLine_ID(p_C_InvoiceLine_ID);
				//2025-11-19 added by shanzida
				invoiceline.set_ValueOfColumn("TDSexempted", true);
				invoiceline.set_ValueOfColumn("VDSexempted", true);
				invoiceline.set_ValueOfColumn("actual_invLine_ID", p_C_InvoiceLine_ID);
				

				if (!invoiceline.save()){
					info=info+" Can not save Invoice Line.";
					IsCommit=false;
				}	
				
			}
					
		}
		
		if(IsCommit == true){
			boolean isProcessed=false;

			invoice.setDocAction(invoice.DOCACTION_Complete);
			isProcessed=invoice.processIt(invoice.DOCACTION_Complete);
			
			if(!isProcessed){
				IsCommit=false;
			}
			else
			{
				invoice.setDocStatus(invoice.DOCSTATUS_Completed);
				if(!invoice.save()) 
					IsCommit=false;		
			}
		}
		
		if(IsCommit == true) {
			return invoice.getC_Invoice_ID();
		}
		return 0;
	}
	
	
	public int CreateTDSVDS(int invID,String desc,ArrayList lineList,String PORef,boolean isSoTRx
			,int docType_ID,String trxName,Timestamp DateTrx,int C_Order_ID)
	{
		Boolean IsCommit=true;
		String info="";
		MInvoice inv=new MInvoice(Env.getCtx(),invID,trxName);

		//int C_DocType_ID = getInv_DocType();
		//Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");

		MInvoice invoice = new MInvoice (Env.getCtx(), 0,trxName);
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);
		invoice.setC_DocType_ID(docType_ID);
		invoice.setC_DocTypeTarget_ID(docType_ID);
		invoice.setIsSOTrx(false);
		invoice.setPOReference(PORef); //==="BillCheck:"+billCheck.getT_Bill_Checking_ID()
		invoice.setDescription(desc); //ptype+" Deduction for Bill : "+billCheck.getBill_Number()

		if( C_Order_ID > 0){
			MOrder ordr=new MOrder (Env.getCtx(),inv.getC_Order_ID(),trxName );			
			invoice.setAD_Org_ID(inv.getAD_Org_ID());
			invoice.setC_BPartner_ID(inv.getC_BPartner_ID()); 
			invoice.setM_PriceList_ID(ordr.getM_PriceList_ID());
			 if(ordr.getC_DocType_ID()>0){
				 MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
				if (dt.getName().equals("L/C Purchase Order")){
					invoice.setDescription("PO DocNo : "+ordr.getDocumentNo());
				}
				else {
					 invoice.setC_Order_ID(inv.getC_Order_ID());
				 }
			 }			
		}
		else{			
			invoice.setAD_Org_ID(inv.getAD_Org_ID());
			invoice.setC_BPartner_ID(inv.getC_BPartner_ID());
			invoice.setM_PriceList_ID(inv.getM_PriceList_ID());
		}
		
		if (!invoice.save()){
			info=info+" Can not save Invoice.";
			IsCommit=false;
		}
		else{
			info=info+" Credit Memo Invoice : "+ invoice.getDocumentNo();
			
			for(int i=0;i<lineList.size();i++) {
				Vector line1=(Vector)lineList.get(i);
				int p_C_InvoiceLine_ID = (Integer)line1.get(0);
				int service_prodID = (Integer)line1.get(1);
	        	BigDecimal amount = (BigDecimal)line1.get(2);
	        	BigDecimal rate = (BigDecimal)line1.get(3);
	        	int tds_ID = (Integer)line1.get(4);
				String type = (String)line1.get(5);
	        	
	        	MInvoiceLine invoiceline = new MInvoiceLine (invoice);
				
				invoiceline.setM_Product_ID(service_prodID);  
				invoiceline.setQtyInvoiced(Env.ONE);
				invoiceline.setQtyEntered(Env.ONE);
				invoiceline.setPriceActual(amount);
				invoiceline.setPriceEntered(amount);
				invoiceline.setPriceLimit(amount);
				//invoiceline.setDescription();
//				invoiceline.setTDSexempted(true); 
//				invoiceline.setVDSexempted(true); 
//				invoiceline.setactual_invLine_ID(p_C_InvoiceLine_ID);
				
				//2025-11-19 added by shanzida
				invoiceline.set_ValueOfColumn("TDSexempted", true);
				invoiceline.set_ValueOfColumn("VDSexempted", true);
				invoiceline.set_ValueOfColumn("actual_invLine_ID", p_C_InvoiceLine_ID);
				invoiceline.setDescription(type+" | Rate : "+rate);

				if(type.equals("TDS") && tds_ID > 0) {
					invoiceline.set_ValueOfColumn("T_TDS_ID", tds_ID);
				}
				if (!invoiceline.save()){
					info=info+" Can not save Invoice Line."+type;
					IsCommit=false;
				}	
				
			}
					
		}
		
		if(IsCommit == true){
			boolean isProcessed=false;

			invoice.setDocAction(invoice.DOCACTION_Complete);
			isProcessed=invoice.processIt(invoice.DOCACTION_Complete);
			
			if(!isProcessed){
				IsCommit=false;
			}
			else
			{
				invoice.setDocStatus(invoice.DOCSTATUS_Completed);
				if(!invoice.save()) 
					IsCommit=false;		
			}
		}
		
		if(IsCommit == true) {
			return invoice.getC_Invoice_ID();
		}
		return 0;
	}
	
	
	public int CreateAllocation(ArrayList lineList,int AD_Org_ID,String trxName,Timestamp DateTrx)
	{
		Boolean IsCommit=true;
		String info="";
		MAllocationHdr alloc=null;
		
		if(lineList != null && lineList.size() > 0) {
			alloc = new MAllocationHdr (Env.getCtx(),0,trxName);
			alloc.setAD_Org_ID(AD_Org_ID);
			alloc.setC_Currency_ID(322); //BDT
			alloc.setDateAcct(DateTrx);
			alloc.setDateTrx(DateTrx);
			boolean isAllocSave=alloc.save();
			if(!isAllocSave){
				info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
				IsCommit=false;
			}
		}
		if(IsCommit == true && alloc != null && alloc.getC_AllocationHdr_ID() > 0) {
			for(int i=0;i<lineList.size();i++) {
				Vector alloc_line = (Vector)lineList.get(i);
				int inv_id = (Integer)alloc_line.get(0);
				int ap_creditMemo_ID = (Integer)alloc_line.get(1);
				BigDecimal payAmt = (BigDecimal)alloc_line.get(2);

				MInvoice billInv=new MInvoice(Env.getCtx(),inv_id,trxName);
				MInvoice invoice=new MInvoice(Env.getCtx(),ap_creditMemo_ID,trxName);
				
				BigDecimal creditMemoAmt = payAmt;
				BigDecimal unallocatedAmt=billInv.getGrandTotal().subtract(getUnAllocatedAmount(inv_id,trxName));
				BigDecimal writeOffAmt=Env.ZERO;

				BigDecimal alloc_amt=Env.ZERO;
			
				if(creditMemoAmt.compareTo(unallocatedAmt) > 0){
					alloc_amt=unallocatedAmt;
				}
				else{
					alloc_amt=creditMemoAmt;
				}
				creditMemoAmt=creditMemoAmt.subtract(alloc_amt);

				BigDecimal overUnderAmt=unallocatedAmt.subtract(alloc_amt);
				BigDecimal overUnderAmt1=payAmt.subtract(alloc_amt);
				
				if((overUnderAmt.abs()).compareTo(Env.ONE) < 0){
					writeOffAmt=overUnderAmt;
					overUnderAmt=Env.ZERO;
				}
				
				if(alloc!= null && alloc.getC_AllocationHdr_ID() >0 && IsCommit !=false){
					MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,trxName);
					aLine.setAD_Org_ID(billInv.getAD_Org_ID());
					aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
					aLine.setC_BPartner_ID(billInv.getC_BPartner_ID());
					aLine.setC_Invoice_ID(billInv.getC_Invoice_ID());
					aLine.setDateTrx(DateTrx);							
					aLine.setAmount(alloc_amt.negate());
					aLine.setWriteOffAmt(writeOffAmt.negate());
					aLine.setOverUnderAmt(overUnderAmt.negate());
				
					
					if(!aLine.save()){
						info=info+"\n<font color=red size=3>Error :Allocation Line not saved for invoice : "+billInv.getDocumentNo()+"</font>";
						IsCommit=false;
					}
				
					MAllocationLine aLine1 = new MAllocationLine (Env.getCtx(),0,trxName);
					aLine1.setAD_Org_ID(invoice.getAD_Org_ID());
					aLine1.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
					aLine1.setC_BPartner_ID(invoice.getC_BPartner_ID());
					aLine1.setC_Invoice_ID(invoice.getC_Invoice_ID());
					aLine1.setDateTrx(DateTrx);							
					aLine1.setAmount(alloc_amt);
					aLine1.setWriteOffAmt(Env.ZERO);
					aLine1.setOverUnderAmt(overUnderAmt1);
				
					
					if(!aLine1.save()){
						info=info+"\n<font color=red size=3>Error :Allocation Line not saved for TDS Deduction : "+invoice.getDocumentNo()+"</font>";
						IsCommit=false;
					}
				}
			}
		}
		
		if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){
			String docstatus=alloc.completeIt();
			if(docstatus.equals(alloc.DOCSTATUS_Completed)){
				alloc.setDocStatus(docstatus);
				if(!alloc.save()){
					info=info+"Allocation header not saved";
					IsCommit=false;
				}				
			}
			else{
				info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
				IsCommit=false;
			}
		}
		
		if(IsCommit == true) {
			return alloc.getC_AllocationHdr_ID();
		}
		
		return 0;
	}
	
	
	public int CreateAllocationWithPayment(ArrayList invList,ArrayList paymentList,int AD_Org_ID,String desc,Timestamp DateTrx,String trxName)
	{
		Boolean IsCommit=true;
		String info="";
		MAllocationHdr alloc=null;
		
		if(invList != null && invList.size() > 0 && paymentList != null && paymentList.size() > 0) {
			alloc = new MAllocationHdr (Env.getCtx(),0,trxName);
			alloc.setAD_Org_ID(AD_Org_ID);
			alloc.setC_Currency_ID(322); //BDT
			alloc.setDateAcct(DateTrx);
			alloc.setDateTrx(DateTrx);
			boolean isAllocSave=alloc.save();
			if(!isAllocSave){
				info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
				IsCommit=false;
			}
		}
		if(IsCommit == true && alloc != null && alloc.getC_AllocationHdr_ID() > 0) {
			
			for(int j=0;j<paymentList.size();j++) {
				Vector pay_list = (Vector)paymentList.get(j);
				int payment_id = (Integer)pay_list.get(0);
				BigDecimal paidAmt = (BigDecimal)pay_list.get(1);
				
				if(payment_id > 0 && paidAmt.compareTo(Env.ZERO) > 0) {

					for(int i=0;i<invList.size();i++) {
						Vector alloc_line = (Vector)invList.get(i);
						int inv_id = (Integer)alloc_line.get(0);
						BigDecimal payAmt = (BigDecimal)alloc_line.get(1);

						MInvoice inv=new MInvoice(Env.getCtx(),inv_id,trxName);
						
						BigDecimal creditMemoAmt = payAmt;
						BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(inv_id,trxName));
						BigDecimal writeOffAmt=Env.ZERO;

						BigDecimal alloc_amt=payAmt;	
						
						if (alloc_amt.compareTo(Env.ZERO) <= 0) {
							continue;
						}

						if (alloc_amt.compareTo(unallocatedAmt) > 0)
							alloc_amt = unallocatedAmt;
						//else
						//	payAmt=payAmt.subtract(alloc_amt);

						
						if (alloc_amt.compareTo(paidAmt) >= 0) {
							alloc_amt = paidAmt;
							paidAmt = Env.ZERO;
						} else {
							paidAmt = paidAmt.subtract(alloc_amt);
						}


						BigDecimal overUnderAmt = unallocatedAmt.subtract(alloc_amt);

						if ((overUnderAmt.abs()).compareTo(Env.ONE) < 0) {
							writeOffAmt = overUnderAmt;
							overUnderAmt = Env.ZERO;
						}

						
						if(alloc!= null && alloc.getC_AllocationHdr_ID() >0 && IsCommit !=false){
							
								MAllocationLine aLine = new MAllocationLine(Env.getCtx(), 0, trxName);
								aLine.setAD_Org_ID(inv.getAD_Org_ID());
								aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());
								aLine.setC_BPartner_ID(inv.getC_BPartner_ID());
								aLine.setC_Invoice_ID(inv.getC_Invoice_ID());
								aLine.setDateTrx(DateTrx);
								aLine.setC_Payment_ID(payment_id);
//		
								aLine.setAmount(alloc_amt.negate());
								aLine.setWriteOffAmt(writeOffAmt.negate());
								aLine.setOverUnderAmt(overUnderAmt.negate());
								if (!aLine.save()) {
									info = info
											+ "\n<font color=red size=3>Error :Allocation Line not saved for payment and invoice allocation : "
											+ inv.getDocumentNo() + "</font>";
									IsCommit = false;
								}
								else {
									payAmt=payAmt.subtract(alloc_amt).subtract(writeOffAmt);
									alloc_line.set(1, payAmt);
								}
							}
						}
					}
				}
			}
		
		if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){
			String docstatus=alloc.completeIt();
			if(docstatus.equals(alloc.DOCSTATUS_Completed)){
				alloc.setDocStatus(docstatus);
				if(!alloc.save()){
					info=info+"Allocation header not saved";
					IsCommit=false;
				}				
			}
			else{
				info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
				IsCommit=false;
			}
		}
		
		if(IsCommit == true) {
			return alloc.getC_AllocationHdr_ID();
		}
		
		return 0;
	}
	
	
	private BigDecimal getUnAllocatedAmount(int C_Invoice_ID,String trxName)
	{
		BigDecimal alloacted=Env.ZERO;
		
		String sql = " Select abs(sum(al.amount))"
				    +" from 	C_invoice inv"
				    +" join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
				    +" join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				    +" where inv.C_Invoice_ID="+C_Invoice_ID+" and ah.docstatus in ('CO','CL') ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(),trxName);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					alloacted=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return alloacted;
	}	
	
}
