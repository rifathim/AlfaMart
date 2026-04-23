/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/

/************************************************************************
 * 																		*
 * @work- This form is for creating summary invoice .               *
 *                                                                      *	
 * 								                                        *
 * 																		*
 * @author Shanzida Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      02-11-2020								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
import org.compiere.model.MBankStatement;
import org.compiere.model.MBankStatementLine;
import org.compiere.model.MCharge;
import org.compiere.model.MDocType;
import org.compiere.model.MElementValue;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPayment;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MRefList;
import org.compiere.model.MInvoice;
//import org.compiere.model.MTInv;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MRole;
import org.compiere.model.MSalesRegion;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.model.MBPartner;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
 import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

/*********************23 sept 2021
 * Payment And Bank Statement With Invoice
 * @author Ayesha
 */

public class WInvCustomerEntry extends CustomViewFormFactory implements IFormController,EventListener , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public ADForm getForm() {
	return form;
	}
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WInvCustomerEntry.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
		
	String versionNo="v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	KeyNamePair[]  BPList;
	Row LeaveColRow=null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	
	Panel assignedEmpListPanel = new Panel();
	
	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	Row assignedEmpRow=null;
	
	private ArrayList m_selectionList = new ArrayList();

	ArrayList m_reqUOMList = new ArrayList();
	ArrayList m_reqProdList = new ArrayList();
	ArrayList m_reqQtyList = new ArrayList();
	ArrayList m_reqPriceList = new ArrayList();
	ArrayList m_orderLineList = new ArrayList();
	ArrayList amountList = new ArrayList();

	private String info="";

	Trx trx = null;
	private WDateEditor dateField = new WDateEditor();

	//Label dateDocLabel=new Label("Requisition Date");
	//private WDateEditor dateDocField = new WDateEditor("dateDoc", true, false, true,null);
	
	Label dateInvoicedLabel=new Label("Invoice Date");
	private WDateEditor dateInvoicedField =new WDateEditor("dateInvoiced", true, false, true,null);
	
	private Label orgLabel = new Label("Organization"); //Organization
	private WEditor orgField;
	private Label orgFieldLabel = new Label("");
	
	private Label BPartnerLabel = new Label("Business Partner");
	private Listbox BPartnerField = new Listbox();
	//10-11-2020
	private Label currencyLabel = new Label("Currency");
	private Listbox currencyField =  new Listbox();
	int c_currency_id = 0;
	
	//09-11-2020
	private Label docTypeLabel = new Label("Document Type");
	private Listbox docTypeField =  new Listbox();
	int c_doctype_id = 0;
		
	private Label stpriceLabel = new Label("Value");
	private WNumberEditor stpriceField =  new WNumberEditor("priceField", false, false, true, DisplayType.Amount, "");
	BigDecimal stprice=new BigDecimal(0.0);
	
	private Label priceListLabel = new Label("Price List");
	private Listbox priceListField =  new Listbox();
	int M_PriceList_ID=0;

	private Label qtyLabel = new Label("Qty");
	private WNumberEditor qtyField =  new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");
	
	private int AD_Org_ID=0;
	int C_BPartner_ID=0;
	int m_priceList_ID=0;
	int AD_Client_ID=0;
	//int M_PriceList_Version_ID=0;
	
	//================== ================
	
	private Label avlQtyLabel = new Label("Available Qty");
	private Label avlQtyField =  new Label();
	
	//===================by ayesha
	private Label paydocTypeLabel = new Label("Payment Document Type");
	private Listbox paydocTypeField =  new Listbox();
	int pay_c_doctype_id = 0;
	
	Label datePayLabel=new Label("Collection Date");
	private WDateEditor datePayField =new WDateEditor("datePay", true, false, true,null);
	
	private Label bankAccLabel = new Label("Account");
	private Listbox bankAccField = new Listbox();
	int C_Bank_Account_ID=0;
	
	int ad_ref_List_ID=0;
	private Label instrumentLabel = new Label("Instr Type");
	private Listbox instrumentField = new Listbox();
	
	int C_Charge_ID=0;
	private Label chargeLabel = new Label("Charge");
	private Listbox chargeField = new Listbox();
	ArrayList m_chargeList = new ArrayList();
	
	int Bank_C_Doctype_ID=0;
	
	private Label LoanListLabel = new Label("Loan No");
	private Listbox LoanListField =  new Listbox();
	int SY_Loan_ID=0;	
	private Groupbox grpProductPanel = new Groupbox();
	Panel productListPanel = new Panel();
	private Textbox descriptiont = new Textbox();
	
	private Label isProvisionLabel = new Label("Provision"); //Is 
	private Checkbox isProvisionfield = new Checkbox();
	
	private Label addressLabel = new Label("Address");
	private Label addressField = new Label();
	
	private Label LoanTypeListLabel = new Label("Loan Type");
	private Listbox LoanTypeListField =  new Listbox();
	int T_LoanType_ID=0;	
		
	private Label SubLoanTypeListLabel = new Label("Sub Loan Type");
	private Listbox SubLoanTypeListField =  new Listbox();
	int T_LoanSubType_ID=0;
	
	private Label BranchLabel = new Label("Branch");
	private Label BranchNameLabel = new Label("");
	//end
	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();
	int C_BP_Group_ID = 0;
	int location_ID=0;
	private Label LocationLabel = new Label("Location");
	private Listbox LocationField = new Listbox();

	Label activityLabel1=new Label("Segment");
	private Listbox activityField1 = new Listbox();
	int Segment_ID=0;
	
	private Label functionLabel = new Label("Department");
	private Listbox functionField =  new Listbox();
	int function_ID=0;
	
	ArrayList m_segmentList = new ArrayList();
	ArrayList functionList = new ArrayList();
	//end
	
	public WInvCustomerEntry()
	{	 
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			form.appendChild(grpSelectionPanel);
			
			grpProductPanel.setStyle("height:9%;width:100%; left:0%; overflow:auto; position:absolute;"); //background:#FAF0E6; 
			form.appendChild(grpProductPanel);
	
			Caption caption = new Caption("List");
			grpSelectProd.appendChild(caption);
			grpSelectProd.setVisible(true);
			grpSelectProd.setStyle("height:50%;overflow:auto;position:absolute;width:99%;top:30%;");
			form.appendChild(grpSelectProd);
			
			grpTotal.setStyle("height:7%;overflow:auto;position:absolute;width:99%;top:85%;");
			form.appendChild(grpTotal);

			confirmPanel.setStyle("height:10%;width:94%;top:94%;left:0%;position:absolute");
			form.appendChild(confirmPanel);
			form.setBorder("normal");
			
			addtotalpanel();
		
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}	
	}

	

	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);				
		//M_Product
		//int AD_Column_ID = 1402;
		//MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		//productSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		//productSearch.addValueChangeListener(this);
		
		AD_User_ID=Env.getAD_User_ID(Env.getCtx());
		
		df.setMinimumFractionDigits(2);
		df.setMaximumFractionDigits(2);
	}
	//getPriceList added by shanzida 29-10-2020
	int p_M_PriceList_ID=0;
	
	private void getPriceLists(){
		
		 p_M_PriceList_ID=0;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		

		sql = new StringBuffer("");
		sql.append( "select * from  M_PriceList where  isActive='Y' and ad_client_id=" +AD_Client_ID);

		//System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					p_M_PriceList_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	
	
	}
	//12-11-2020
    private int  getTaxLists(int AD_Org_ID){
		
		int C_Tax_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		MDocType dt = new MDocType(Env.getCtx(),c_doctype_id,null);
		String isSalesTax="Y";
		if(dt.getDocBaseType().equals("API"))
			isSalesTax="N";
			
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		sql.append("Select C_Tax_ID,name,rate from  C_Tax" +
				" where  issalestax='"+isSalesTax+"'" + 
				" AND AD_Client_ID=" +AD_Client_ID+
				" AND isActive='Y' AND AD_Org_ID = " +AD_Org_ID +
				" order by C_Tax_ID");

		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				C_Tax_ID=rs.getInt(1);

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		
		return C_Tax_ID;
	}
	

	private BigDecimal getPrice(int prod_id){
		
		BigDecimal price=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int pid=0;
		String pval="";
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Timestamp dateinvoice=(Timestamp)dateInvoicedField.getValue();
		
		String sqlExt1="";

		sql = new StringBuffer("");
		
		sql.append("select p.M_Product_ID,p.Value as pValue,mp.pricestd as pricelist,mp.pricelimit as pricelimit from M_ProductPrice mp " +
				" INNER JOIN M_Product p ON (p.M_Product_ID=mp.M_Product_ID)  where"+  
				" p.M_Product_ID =" + prod_id+
				" AND  M_PriceList_Version_ID =(SELECT distinct M_PriceList_Version_ID from M_PriceList_Version where ad_client_id=" +AD_Client_ID+
				" and M_priceList_ID = "+p_M_PriceList_ID+
				" and validfrom = "
				+ "(Select max(validfrom) from M_PriceList_Version where isActive='Y' and M_priceList_ID = "+p_M_PriceList_ID
				+ " and validfrom <= (SELECT TO_TIMESTAMP('"+dateinvoice+"', 'YY-MM-DD HH24:MI:SS.FF') FROM DUAL)))"
						);

		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				conf=true;
				pid=rs.getInt(1);
				pval=rs.getString(2);
				price=rs.getBigDecimal(3);
				if(pid!=0){
					
					price=rs.getBigDecimal(3);
				}						
			}
			
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return price;
	}
//end 01-11-2020 getPrice(int prod_id) add by shanzida
	
	
	Row crow1 = null;
	private void createSelectionPanel ()
	{
		Caption caption = new Caption("Invoice");
		
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();	
		//row1.setSpans("1,3,1,1,1,1");
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		
		row1.appendCellChild(orgLabel,2);
		orgLabel.setStyle("font-weight:bold");
		//row1.appendChild(orgField.getComponent());
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		MOrg org=new MOrg(Env.getCtx(),AD_Org_ID,null);
		orgFieldLabel.setValue(org.getName());
		row1.appendCellChild(orgFieldLabel,3);
		
	//	row1.appendCellChild(LoanTypeListLabel,1);
		LoanTypeListLabel.setStyle("font-weight:bold");
		LoanTypeListField.setRows(1);
		LoanTypeListField.setMold("select");
		LoanTypeListField.setName("type");
		KeyNamePair[] LoanTypeListKeyNamePair = getLoanTypeList();
		LoanTypeListField.setRows(1);
		LoanTypeListField.setMold("select");
		LoanTypeListField.setWidth("180px");
		
		for (int i = 0; i < LoanTypeListKeyNamePair.length; i++)
		{
			LoanTypeListField.appendItem(LoanTypeListKeyNamePair[i].getName(), LoanTypeListKeyNamePair[i]);
		}
		LoanTypeListField.setEnabled(true);
		LoanTypeListField.addActionListener(this);
	//	row1.appendCellChild(LoanTypeListField,3);
		
	//	row1.appendCellChild(SubLoanTypeListLabel,1);
		SubLoanTypeListLabel.setStyle("font-weight:bold");
		SubLoanTypeListField.setRows(1);
		SubLoanTypeListField.setMold("select");
		SubLoanTypeListField.setName("type");
		KeyNamePair[] SubLoanTypeListKeyNamePair = getLoanSubTypeList(T_LoanType_ID);
		SubLoanTypeListField.setRows(1);
		SubLoanTypeListField.setMold("select");
		SubLoanTypeListField.setWidth("180px");
		
		for (int i = 0; i < SubLoanTypeListKeyNamePair.length; i++)
		{
			SubLoanTypeListField.appendItem(SubLoanTypeListKeyNamePair[i].getName(), SubLoanTypeListKeyNamePair[i]);
		}
		SubLoanTypeListField.setEnabled(true);
		SubLoanTypeListField.addActionListener(this);
	//	row1.appendCellChild(SubLoanTypeListField,4);
		
	//	row1.appendCellChild(LoanListLabel,1);
		LoanListLabel.setStyle("font-weight:bold");
		LoanListField.setRows(1);
		LoanListField.setMold("select");
		LoanListField.setName("type");
		KeyNamePair[] LoanListKeyNamePair = getLoanList();
		LoanListField.setRows(1);
		LoanListField.setMold("select");
		LoanListField.setWidth("180px");
		
		for (int i = 0; i < LoanListKeyNamePair.length; i++)
		{
			LoanListField.appendItem(LoanListKeyNamePair[i].getName(), LoanListKeyNamePair[i]);
		}
		LoanListField.setEnabled(true);
		LoanListField.addActionListener(this);
	//	row1.appendCellChild(LoanListField,3);
		
		
		//row1.appendCellChild(docTypeLabel,1);
		docTypeLabel.setStyle("font-weight:bold");
       // row1.appendCellChild(docTypeField,2);
		
		docTypeField.setRows(1);
		docTypeField.setMold("select");
		docTypeField.setName("type");
		KeyNamePair[] docTypeKeyNamePair = getDocType();
		docTypeField.setRows(1);
		docTypeField.setMold("select");
		
		for (int i = 0; i < docTypeKeyNamePair.length; i++)
		{
			docTypeField.appendItem(docTypeKeyNamePair[i].getName(), docTypeKeyNamePair[i]);
		}
		docTypeField.setEnabled(true);
		docTypeField.addActionListener(this);
		
		//row1= rows.newRow();	
		//row1.setStyle("border-width:0.1px;background-color : #F0F8FF");
		
		isProvisionLabel.setStyle("font-weight:bold");
		row1.appendCellChild(isProvisionLabel,1);
		isProvisionfield.addActionListener(this);
		row1.appendCellChild(isProvisionfield,1);
		isProvisionfield.setSelected(true);
		
		bpgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(bpgLabel, 1);
		bpgField.setRows(1);
		bpgField.setMold("select");
		KeyNamePair[] bpgFieldKeyNamePair = getBPGroup();

		for (int i = 0; i < bpgFieldKeyNamePair.length; i++) {
			bpgField.appendItem(bpgFieldKeyNamePair[i].getName(), bpgFieldKeyNamePair[i]);
		}
		row1.appendCellChild(bpgField, 2);
	//	bpgField.setStyle("width:130px");
		ZKUpdateUtil.setWidth(bpgField, "100%");
		bpgField.addActionListener(this);
				
		KeyNamePair[] BPartnerKeyNamePair = getBPartners(""+AD_Org_ID);
		BPartnerField.setRows(1);
		BPartnerField.setMold("select");
		BPartnerField.setName("selectionBPartner");
		
		for (int i = 0; i < BPartnerKeyNamePair.length; i++)
		{
			BPartnerField.appendItem(BPartnerKeyNamePair[i].getName(), BPartnerKeyNamePair[i]);
			if(BPartnerKeyNamePair!=null && BPartnerKeyNamePair.length ==2)
			{	
				if(BPartnerKeyNamePair[i].getKey() !=-1)
				{
					BPartnerField.setSelectedIndex(1);
					C_BPartner_ID=BPartnerKeyNamePair[i].getKey();
				}
			}
		}
		row1.appendCellChild(BPartnerLabel,2);
		BPartnerLabel.setStyle("font-weight:bold");
		row1.appendCellChild(BPartnerField,3);
		BPartnerField.addEventListener(Events.ON_SELECT, this);
		//BPartnerField.setWidth("180px");
		ZKUpdateUtil.setWidth(BPartnerField, "100%");
		
		addressLabel.setStyle("font-weight:bold");
		row1.appendCellChild(addressLabel,1);
		row1.appendCellChild(addressField,4);
		
		row1 = rows.newRow();
		//row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		row1.setStyle("border-width:0.1px;background-color : #F0F8FF");
		
		dateInvoicedLabel.setStyle("font-weight: bold");
		row1.appendCellChild(dateInvoicedLabel,2);
		row1.appendCellChild(dateInvoicedField.getComponent(),3);
		
		LocationLabel.setStyle("font-weight:bold");
		row1.appendCellChild(LocationLabel, 1);
		LocationField.setRows(1);
		LocationField.setMold("select");
		KeyNamePair[] lFieldKeyNamePair = getLocation();

		for (int i = 0; i < lFieldKeyNamePair.length; i++) {
			LocationField.appendItem(lFieldKeyNamePair[i].getName(), lFieldKeyNamePair[i]);
		}
		LocationField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(LocationField, 4);
		//LocationField.setStyle("width:200px");
		ZKUpdateUtil.setWidth(LocationField, "100%");
		
		Label Desc = new Label();
		Desc.setValue("Description");
		Desc.setStyle("font-weight:bold");
		//Desc.setStyle("");
		row1.appendCellChild(Desc,2);
		descriptiont.setMultiline(true);
		row1.appendCellChild(descriptiont,8);
		descriptiont.setStyle("width:100%;height:100%;left:3%");
				
		//row1.appendCellChild(paydocTypeLabel,1);
		paydocTypeLabel.setStyle("font-weight:bold");
		paydocTypeField.setRows(1);
		paydocTypeField.setMold("select");
		paydocTypeField.setName("type");
		KeyNamePair[] docTypeKeyNamePair1 = getPayDocType();
		paydocTypeField.setRows(1);
		paydocTypeField.setMold("select");
		
		for (int i = 0; i < docTypeKeyNamePair1.length; i++)
		{
			paydocTypeField.appendItem(docTypeKeyNamePair1[i].getName(), docTypeKeyNamePair1[i]);
		}
		paydocTypeField.setEnabled(true);
		paydocTypeField.addActionListener(this);
		paydocTypeField.setWidth("180px");
		//row1.appendCellChild(paydocTypeField,3);

		crow1 = rows.newRow();
		crow1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		
		datePayLabel.setStyle("font-weight: bold");
		crow1.appendCellChild(datePayLabel,2);
		crow1.appendCellChild(datePayField.getComponent(),3);
						
		instrumentField.setRows(1);
		instrumentField.setMold("select");
		instrumentField.setName("Instrument type");				
		KeyNamePair[] refNamePair = getRef();
		
		for (int i = 0; i < refNamePair.length; i++)
		{
			instrumentField.appendItem(refNamePair[i].getName(), refNamePair[i]);
		}						
		instrumentLabel.setStyle("font-weight:bold");
		crow1.appendCellChild(instrumentLabel,1);
		crow1.appendCellChild(instrumentField,3);
		instrumentField.setWidth("180px");
		instrumentField.addActionListener(this);
		instrumentField.addEventListener(Events.ON_SELECT, this);
		
		crow1.appendCellChild(bankAccLabel,1);
		bankAccLabel.setStyle("font-weight:bold");
		bankAccField.setRows(1);
		bankAccField.setMold("select");
		KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();
		Object bankAccFieldvalue =null;
		for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
		{
			bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);			
		}
		crow1.appendCellChild(bankAccField,5);
		bankAccField.addActionListener(this);
		//bankAccField.setStyle("width:250px");
		ZKUpdateUtil.setWidth(bankAccField, "100%");
		
		BranchLabel.setStyle("font-weight:bold");
		crow1.appendCellChild(BranchLabel,1);
		crow1.appendCellChild(BranchNameLabel,4);		
		BranchNameLabel.setValue("");
		
		crow1.setVisible(!isSelectionSelected(isProvisionfield));
				
	//	row1 = rows.newRow();
	//	row1.setStyle("border-width:0.1px;background-color :#F0F8FF");
	//	row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		
		
		//////////////////////////////////////////////
				
		grpProductPanel.appendChild(productListPanel);
		productListPanel.setVisible(true);
		
		Rows prows = null;
		Row prow1 = null;
		
		Grid productLayout = new Grid();
		//productLayout.setHeight("100%");
		productListPanel.appendChild(productLayout);
		productLayout.setVisible(true);
		prows = productLayout.newRows();
		
		prow1 = prows.newRow();
		prow1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		prow1.appendCellChild(activityLabel1,1);
		activityLabel1.setStyle("font-weight:bold"); 
		activityField1.setRows(1);
		activityField1.setMold("select"); 
		activityField1.setName("type"); 
		KeyNamePair[] aListKeyNamePair = getActivity(); 
		//activityField.setWidth("150px");
		ZKUpdateUtil.setWidth(activityField1, "100%");
		for (int i = 0; i < aListKeyNamePair.length; i++) {
			 
			activityField1.appendItem(aListKeyNamePair[i].getName(), aListKeyNamePair[i]); 
		} 
		activityField1.setEnabled(true);
		activityField1.addActionListener(this); 
		prow1.appendCellChild(activityField1,2);
		
		prow1.appendCellChild(functionLabel,1);
		functionLabel.setStyle("font-weight:bold");
		functionField.setRows(1);
		functionField.setMold("select");
		functionField.setName("type");
		KeyNamePair[] functionKeyNamePair = getfunction();
		functionField.setRows(1);
		functionField.setMold("select");
		//functionField.setWidth("98%");
		ZKUpdateUtil.setWidth(functionField, "100%");
		for (int i = 0; i < functionKeyNamePair.length; i++)
		{
			functionField.appendItem(functionKeyNamePair[i].getName(), functionKeyNamePair[i]);
		}
		functionField.setEnabled(true);
		functionField.addActionListener(this);
		prow1.appendCellChild(functionField,2);
				
		chargeLabel.setStyle("font-weight:bold");

		prow1.appendCellChild(chargeLabel,1);
		chargeField.setRows(1);
		chargeField.setMold("select");
		KeyNamePair[] chargeFieldKeyNamePair = getCharge();
		
		for (int i = 0; i < chargeFieldKeyNamePair.length; i++)
		{
			chargeField.appendItem(chargeFieldKeyNamePair[i].getName(), chargeFieldKeyNamePair[i]);
		}		
		chargeField.addEventListener(Events.ON_SELECT, this);
		prow1.appendCellChild(chargeField,5);
		//chargeField.setEnabled(false);
		//chargeField.setStyle("width:200px");
		ZKUpdateUtil.setWidth(chargeField, "100%");
		
		prow1.appendCellChild(qtyLabel,1);
		qtyLabel.setStyle("font-weight:bold");
		qtyField.setValue(Env.ONE);
		qtyField.setReadWrite(false);
		prow1.appendCellChild(qtyField.getComponent(),2);
		//qtyField.addValueChangeListener(this);
		
		prow1.appendCellChild(stpriceLabel,1);
		stpriceLabel.setStyle("font-weight:bold");
		prow1.appendCellChild(stpriceField.getComponent(),2);
		stpriceField.addValueChangeListener(this);
				
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);
		getPriceLists();
		//M_PriceList_Version();
	}
	/**
	 * 	Get Array of getBPartners
	 *	@return BPartners
	 */
	private KeyNamePair[] getBPartners(String orgId)
	{
		String extq="";
		if(C_BP_Group_ID > 0) {
			extq=" and  C_BP_Group_ID = "+C_BP_Group_ID+" ";
		}
		
		String sql = ""
			+"SELECT C_BPartner_ID,Name  FROM  C_BPartner  " +
					"WHERE  isActive='Y' "+extq //and AD_Org_ID="+orgId
					+" ORDER BY Name";
		////System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_BPartner", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getBPartners
	
	private KeyNamePair[] getBPGroup() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		String sql = "" + " Select C_BP_Group_ID,name from " + " C_BP_Group  " + " WHERE isActive='Y' and AD_Client_ID="
				+ AD_Client_ID + " " + " order by name";
		return DB.getKeyNamePairs(sql, true);

	}
	
	/**
	 * 	Get Array of getDocType
	 *	@return DocType
	 */
	private KeyNamePair[] getDocType()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"SELECT C_Doctype_ID,name  FROM  C_Doctype  " +
					" WHERE  isActive='Y' and AD_Client_ID="+AD_Client_ID
					+" and docbasetype in ('ARI')"
					+ " and name ='AR Invoice'  "
					+ " ORDER BY name";	
					
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getDocType
	
	/**
	 * 	Get Array of getDocType
	 *	@return DocType
	 */
	//10-11-2020 product category
	private KeyNamePair[] getCategoryType()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
				+"select m_product_category_id,name from m_product_category where ad_client_id="+AD_Client_ID
				+ "and isactive='Y' order by name";	//17 June 09
					
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getProduct(int m_product_category_id)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select 	distinct M_Product_ID,value||'-'||name as prodname "
				+ " from M_Product mp "
				+ " Where mp.isActive='Y' and m_product_category_id="+m_product_category_id
				+ " and mp.ad_client_id="+AD_Client_ID
				+ " order by prodname ";

		return DB.getKeyNamePairs(sql,true);
	}
	//under shipment document no
	private KeyNamePair[] getBillNo(int C_Order_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
				+"select tv.t_inv_id,tv.blno from t_inv tv join t_lc lc on (tv.t_lc_id=lc.t_lc_id)"
				+ " where tv.ad_client_id="+AD_Client_ID
				+" and lc.isactive='Y' and lc.c_order_id="+C_Order_ID
				+ " order by tv.blno";	
					
		return DB.getKeyNamePairs(sql, true);
	}
	//Proforma Invoice
	private KeyNamePair[] getProformaInv(int C_BPartner_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//int C_Order_ID=Env.getC_Order_ID(Env.getCtx());//mm
		String sql = ""
				+"select T_PROFORMAINVOICE_ID,pi_no from T_PROFORMAINVOICE where ad_client_id="+AD_Client_ID
				+ "and isactive='Y' and C_BPartner_ID="+C_BPartner_ID
				+ "order by pi_no";	
					
		return DB.getKeyNamePairs(sql, true);
	}
	private KeyNamePair[] getCurrency()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
				+"select c_currency_id,iso_code from c_currency where isactive='Y' and iso_code in ('BDT','EUR','USD')"
				+ "order by iso_code";	
					
		return DB.getKeyNamePairs(sql, true);
	}
	//10-11-220
	private KeyNamePair[] getPriceList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"SELECT M_PriceList_ID,name  FROM  M_PriceList  " +
					" WHERE  isActive='Y' and AD_Client_ID="+AD_Client_ID
					+" ORDER BY name";	//and isSoPriceList='N'
		
		return DB.getKeyNamePairs(sql, true);
	}
	private KeyNamePair[] getLoanList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String extq="";
		if(T_LoanSubType_ID >0 ) {
			extq=extq+" and T_LoanSubType_ID = "+T_LoanSubType_ID+" ";			
		}				
		String sql = ""
			+"SELECT SY_Loan_ID,name  FROM  SY_Loan  " +
					" WHERE  isActive='Y' and AD_Client_ID="+AD_Client_ID
					+" and T_LoanType_ID = "+T_LoanType_ID+extq
					+" and AD_Org_ID = "+AD_Org_ID
					+" ORDER BY name";	//and isSoPriceList='N'
		
		return DB.getKeyNamePairs(sql, true);
	}
	private KeyNamePair[] getLoanTypeList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"SELECT T_LoanType_ID ,name  FROM  T_LoanType  " +
					" WHERE  isActive='Y' and AD_Client_ID="+AD_Client_ID
					+" ORDER BY name";	//and isSoPriceList='N'
		
		return DB.getKeyNamePairs(sql, true);
	}
	private KeyNamePair[] getLoanSubTypeList(int LoanType_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"SELECT T_LoanSubType_ID ,name  FROM  T_LoanSubType  " +
					" WHERE  isActive='Y' and AD_Client_ID="+AD_Client_ID
					+" and T_LoanType_ID = "+LoanType_ID
					+" ORDER BY name";	//and isSoPriceList='N'
		
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getPriorityList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "SELECT AD_Ref_List_ID,name FROM AD_Ref_List WHERE AD_Reference_ID=154 and isActive='Y'";	
					
		return DB.getKeyNamePairs(sql, true);
		
	}
	
	private KeyNamePair[] getUOM(int M_Product_ID)
	{
		String sql = " Select C_UOM_ID,UOMSymbol from C_UOM where"
				+ " ( "
				+ " EXISTS ( "
				/* UOM is a default UOM and no product selected */
				+ " SELECT * FROM C_UOM uu WHERE C_UOM.C_UOM_ID=uu.C_UOM_ID AND IsActive ='Y' AND IsDefault='Y' AND "+M_Product_ID+"=0) "
				+ " OR EXISTS ( "
				/* UOM is the products UOM */
				+ " SELECT * FROM M_Product p WHERE C_UOM.C_UOM_ID=p.C_UOM_ID AND p.M_Product_ID="+M_Product_ID+") "
				+ " OR EXISTS ( "
				/* For the products UOM there is a conversion that is explicitly bound to the product */
				+ " SELECT * FROM M_Product p INNER JOIN C_UOM_Conversion c ON (p.C_UOM_ID=c.C_UOM_ID AND p.M_PRODUCT_ID=c.M_Product_ID AND c.IsActive ='Y' ) "
				+ " WHERE C_UOM.C_UOM_ID=c.C_UOM_TO_ID AND p.M_Product_ID="+M_Product_ID+" ) "
				+ " OR EXISTS ( "
				/* For the products UOM there is a conversion that is not bound to any product explicitly */
				+ " SELECT * "
				+ " FROM M_Product p INNER JOIN C_UOM_Conversion c ON (p.C_UOM_ID=c.C_UOM_ID AND c.M_Product_ID IS NULL AND c.IsActive ='Y' )"
				+ " WHERE C_UOM.C_UOM_ID=c.C_UOM_TO_ID AND p.M_Product_ID="+M_Product_ID+")"
				+ ") order by UOMSymbol ";
		return DB.getKeyNamePairs(sql, true);

	}	//	getDiscountCategory

	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		
		if(((String)name).equals("AD_Org_ID"))
		{
			if(value !="")
			{	
				AD_Org_ID=Integer.parseInt((""+value));
			}

		}
		else if(((String)name).equals("rqtyField"))
		{
			
		}
		else if(((String)name).equals("C_Order_ID"))
		{
			
		}
		else if (name.equals("M_Product_ID"))
		{
			
		}

		else if (name.equals("priceField"))
		{
			stpriceField.setValue(value);
			stprice = (BigDecimal)stpriceField.getValue(); //11-11-2020
			if(value !=null)
			{
				BigDecimal qty = (BigDecimal)qtyField.getValue();	
				
				if(qty.compareTo(Env.ZERO) <= 0){
					stpriceField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Qty must be greater than ZERO.");
					return;
				}
				
				if(C_Charge_ID <=0) {
					return;
				}
				
				if(m_chargeList.contains(C_Charge_ID)){
					stpriceField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Entered Charge Already Exist.");
					qtyField.setValue(Env.ONE);
					return;
				}
				if(stprice.compareTo(Env.ZERO) <= 0){
					stpriceField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Price must be greater than ZERO.");
					return;
				}
				
				if(Segment_ID <= 0){
					stpriceField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Please select segment");
					return;
				}
				
				if(function_ID <= 0){
					stpriceField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Please select segment");
					return;
				}
				
				if(m_selectionList != null && m_selectionList.size() > 0){
					int sl=m_selectionList.size()+1;
					addDisplay(sl,qty,stprice,Segment_ID,function_ID);
				}
				else{
					addReqList();
					addDisplay(1,qty,stprice,Segment_ID,function_ID);
				}
				
				TotalField.setValue(df.format(totalAmt));
				qtyField.setValue(Env.ONE);
				C_Charge_ID=0;
				avlQtyField.setValue("");
				stpriceField.setValue(null);
				chargeField.setValue(null);
				
				Segment_ID=0;
				activityField1.setValue(null);
				
				functionField.setValue(null);
				function_ID=0;
				return;
			}
		}

		
	}
	
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == BPartnerField)
		{
			C_BPartner_ID=0;
			ListItem listitemBPartner = BPartnerField.getSelectedItem();
			KeyNamePair BPartnerFieldKeyNamePair = null;
			Object BPartnerFieldvalue=null;
			
			if (listitemBPartner != null)
			{
				BPartnerFieldKeyNamePair = (KeyNamePair)listitemBPartner.getValue();
				BPartnerFieldvalue= BPartnerFieldKeyNamePair.getKey();
				C_BPartner_ID=Integer.valueOf( BPartnerFieldvalue+"").intValue();
			}
			addressField.setValue("");
			String address="";
			PreparedStatement pstmt = null;
		    ResultSet rs = null;
		    String sql ="";
			try
			{
				 sql = ("select cbl.C_BPartner_Location_ID,address1 from C_Location " +
						" join C_BPartner_Location cbl on cbl.C_Location_ID=C_Location.C_Location_Id " +
						" join C_BPartner cb on cb.C_BPartner_ID=cbl.C_BPartner_ID " +
						" where cb.C_BPartner_ID=" +C_BPartner_ID+
						//" and isshipto='Y'"+
						 " ");
				//System.out.println("sql"+sql);
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next())
				{
					address =rs.getString(2);
					
				}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e2)
			{
				log.log(Level.SEVERE, sql.toString(), e2);
			}
			if(address !=null) {
				
				addressField.setValue(address);
			}	
			
		}
		else if (source == functionField)
		{
			function_ID=0;
			ListItem listitemWareHouse = functionField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				function_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
		}
		else if(source == activityField1) 
		{
			Segment_ID  = 0;
			ListItem listPeriod = activityField1.getSelectedItem();
			Object levelFieldValue =null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null)
			{				
				levelFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				levelFieldValue= levelFieldKeyNamePair.getKey();
				Segment_ID =Integer.valueOf( levelFieldValue+"").intValue();
			}			
		}
		else if (source == LocationField) {
			location_ID = 0;
			ListItem listitemBPartner = LocationField.getSelectedItem();
			KeyNamePair BPartnerFieldKeyNamePair = null;
			Object BPartnerFieldvalue = null;

			if (listitemBPartner != null) {
				BPartnerFieldKeyNamePair = (KeyNamePair) listitemBPartner.getValue();
				BPartnerFieldvalue = BPartnerFieldKeyNamePair.getKey();
				location_ID = Integer.valueOf(BPartnerFieldvalue + "").intValue();
			}
		} 
		else if (source == bpgField) {

			ListItem listItembankAcc = bpgField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			C_BP_Group_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				C_BP_Group_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
			
			C_BPartner_ID = 0;
			BPartnerField.removeAllItems();
			KeyNamePair[] BPartnerKeyNamePair = getBPartners(""+AD_Org_ID);
			for (int i = 0; i < BPartnerKeyNamePair.length; i++)
			{
				BPartnerField.appendItem(BPartnerKeyNamePair[i].getName(), BPartnerKeyNamePair[i]);
				if(BPartnerKeyNamePair!=null && BPartnerKeyNamePair.length ==2)
				{	
					if(BPartnerKeyNamePair[i].getKey() !=-1)
					{
						BPartnerField.setSelectedIndex(1);
						C_BPartner_ID=BPartnerKeyNamePair[i].getKey();
					}
				}
			}						
			addressField.setValue("");

		} 
		else if(source == LoanListField) {
			
			SY_Loan_ID=0;
			ListItem listitemBPartner = LoanListField.getSelectedItem();
			KeyNamePair BPartnerFieldKeyNamePair = null;
			Object BPartnerFieldvalue=null;
			
			if (listitemBPartner != null)
			{
				BPartnerFieldKeyNamePair = (KeyNamePair)listitemBPartner.getValue();
				BPartnerFieldvalue= BPartnerFieldKeyNamePair.getKey();
				SY_Loan_ID=Integer.valueOf( BPartnerFieldvalue+"").intValue();
			}	
			
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			int BPartner_ID=0;
			PreparedStatement pstmt = null;
		    ResultSet rs = null;
		    String sql ="";
			try
			{
				 sql = "select coalesce(C_BPartner_ID,0) "
				 		+ " from SY_Loan  " +
						" where SY_Loan_ID =" +SY_Loan_ID+" and AD_Client_ID = "+AD_Client_ID;
				 
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next())
				{
					BPartner_ID =rs.getInt(1);
					
				}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e2)
			{
				log.log(Level.SEVERE, sql.toString(), e2);
			}
			
			KeyNamePair[] BPartnerKeyNamePair = getBPartners(""+AD_Org_ID);
			BPartnerField.removeAllItems();
			for (int i = 0; i < BPartnerKeyNamePair.length; i++)
			{
				BPartnerField.appendItem(BPartnerKeyNamePair[i].getName(), BPartnerKeyNamePair[i]);
				if(BPartnerKeyNamePair[i].getKey() !=-1 
							 && BPartnerKeyNamePair[i].getKey()==BPartner_ID)
				{
					MBPartner userBp=new MBPartner(Env.getCtx(),BPartner_ID,null);

					BPartnerField.setValue(userBp.getName());
					C_BPartner_ID=BPartnerKeyNamePair[i].getKey();
					
				}
				
			}
			
			if(BPartner_ID >0) {
				String address="";
				PreparedStatement pstmt1 = null;
			    ResultSet rs1 = null;
			    sql ="";
				try
				{
					 sql = ("select cbl.C_BPartner_Location_ID,address1 from C_Location " +
							" join C_BPartner_Location cbl on cbl.C_Location_ID=C_Location.C_Location_Id " +
							" join C_BPartner cb on cb.C_BPartner_ID=cbl.C_BPartner_ID " +
							" where cb.C_BPartner_ID=" +BPartner_ID+
							//" and isshipto='Y'"+
							 " ");
					//System.out.println("sql"+sql);
					pstmt1 = DB.prepareStatement(sql.toString(), null);
					rs1 = pstmt1.executeQuery();
					while (rs1.next())
					{
						address =rs1.getString(2);
						
					}
					rs1.close();
					pstmt1.close();
				}
				catch (SQLException e2)
				{
					log.log(Level.SEVERE, sql.toString(), e2);
				}
				if(address !=null) {
					
					addressField.setValue(address);
				}					
			}
		}
		else if(source == LoanTypeListField) {
			
			T_LoanType_ID=0;
			ListItem listitemBPartner = LoanTypeListField.getSelectedItem();
			KeyNamePair BPartnerFieldKeyNamePair = null;
			Object BPartnerFieldvalue=null;
			
			if (listitemBPartner != null)
			{
				BPartnerFieldKeyNamePair = (KeyNamePair)listitemBPartner.getValue();
				BPartnerFieldvalue= BPartnerFieldKeyNamePair.getKey();
				T_LoanType_ID=Integer.valueOf( BPartnerFieldvalue+"").intValue();
			}	
			T_LoanSubType_ID=0;
			SubLoanTypeListField.removeAllItems();
			KeyNamePair[] SubLoanTypeListKeyNamePair = getLoanSubTypeList(T_LoanType_ID);
			for (int i = 0; i < SubLoanTypeListKeyNamePair.length; i++)
			{
				SubLoanTypeListField.appendItem(SubLoanTypeListKeyNamePair[i].getName(), SubLoanTypeListKeyNamePair[i]);
			}
			SY_Loan_ID=0;
			LoanListField.removeAllItems();
			KeyNamePair[] LoanListKeyNamePair = getLoanList();
			for (int i = 0; i < LoanListKeyNamePair.length; i++)
			{
				LoanListField.appendItem(LoanListKeyNamePair[i].getName(), LoanListKeyNamePair[i]);
			}
			
		}
		else if(source == SubLoanTypeListField) {
			
			T_LoanSubType_ID=0;
			ListItem listitemBPartner = SubLoanTypeListField.getSelectedItem();
			KeyNamePair BPartnerFieldKeyNamePair = null;
			Object BPartnerFieldvalue=null;
			
			if (listitemBPartner != null)
			{
				BPartnerFieldKeyNamePair = (KeyNamePair)listitemBPartner.getValue();
				BPartnerFieldvalue= BPartnerFieldKeyNamePair.getKey();
				T_LoanSubType_ID=Integer.valueOf( BPartnerFieldvalue+"").intValue();
			}	
			SY_Loan_ID=0;
			LoanListField.removeAllItems();
			KeyNamePair[] LoanListKeyNamePair = getLoanList();
			for (int i = 0; i < LoanListKeyNamePair.length; i++)
			{
				LoanListField.appendItem(LoanListKeyNamePair[i].getName(), LoanListKeyNamePair[i]);
			}		
		}
		else if (source == priceListField)
		{
			m_priceList_ID=0;
			ListItem listitemBPartner = priceListField.getSelectedItem();
			KeyNamePair BPartnerFieldKeyNamePair = null;
			Object BPartnerFieldvalue=null;
			
			if (listitemBPartner != null)
			{
				BPartnerFieldKeyNamePair = (KeyNamePair)listitemBPartner.getValue();
				BPartnerFieldvalue= BPartnerFieldKeyNamePair.getKey();
				m_priceList_ID=Integer.valueOf( BPartnerFieldvalue+"").intValue();
			}
		}
		else if (source == currencyField)
		{
			c_currency_id=0;
			ListItem listitemBPartner = currencyField.getSelectedItem();
			KeyNamePair BPartnerFieldKeyNamePair = null;
			Object BPartnerFieldvalue=null;
			
			if (listitemBPartner != null)
			{
				BPartnerFieldKeyNamePair = (KeyNamePair)listitemBPartner.getValue();
				BPartnerFieldvalue= BPartnerFieldKeyNamePair.getKey();
				c_currency_id=Integer.valueOf( BPartnerFieldvalue+"").intValue();
			}
		}
		else if (source == currencyField)
		{
			c_currency_id=0;
			ListItem listitemBPartner = currencyField.getSelectedItem();
			KeyNamePair BPartnerFieldKeyNamePair = null;
			Object BPartnerFieldvalue=null;
			
			if (listitemBPartner != null)
			{
				BPartnerFieldKeyNamePair = (KeyNamePair)listitemBPartner.getValue();
				BPartnerFieldvalue= BPartnerFieldKeyNamePair.getKey();
				c_currency_id=Integer.valueOf( BPartnerFieldvalue+"").intValue();
			}
		}
		else if (source == docTypeField)
		{
			c_doctype_id=0;
			ListItem listitemBPartner = docTypeField.getSelectedItem();
			KeyNamePair BPartnerFieldKeyNamePair = null;
			Object BPartnerFieldvalue=null;
			
			if (listitemBPartner != null)
			{
				BPartnerFieldKeyNamePair = (KeyNamePair)listitemBPartner.getValue();
				BPartnerFieldvalue= BPartnerFieldKeyNamePair.getKey();
				c_doctype_id=Integer.valueOf( BPartnerFieldvalue+"").intValue();
			}
			//qtyField.getComponent().getDecimalBox().setFocus(true);
			
			if(c_doctype_id >0) {
				MDocType doc=new MDocType(Env.getCtx(),c_doctype_id,null);
				if(doc.getDocBaseType().equals("API")) {					
					int p_doc_ID = getAPPayID();
					
					KeyNamePair[] docTypeKeyNamePair1 = getPayDocType();
					paydocTypeField.removeAllItems();					
					for (int i = 0; i < docTypeKeyNamePair1.length; i++)
					{
						paydocTypeField.appendItem(docTypeKeyNamePair1[i].getName(), docTypeKeyNamePair1[i]);
						
						int new_paydoc_ID=Integer.valueOf( docTypeKeyNamePair1[i].getKey()+"").intValue();
						
						if(new_paydoc_ID == p_doc_ID) {
							paydocTypeField.setSelectedIndex(i);
							pay_c_doctype_id=new_paydoc_ID;
							
						}
					}
				}else {
					
					int p_doc_ID = getARPayID();
					
					KeyNamePair[] docTypeKeyNamePair1 = getPayDocType();
					paydocTypeField.removeAllItems();					
					for (int i = 0; i < docTypeKeyNamePair1.length; i++)
					{
						paydocTypeField.appendItem(docTypeKeyNamePair1[i].getName(), docTypeKeyNamePair1[i]);
						
						int new_paydoc_ID=Integer.valueOf( docTypeKeyNamePair1[i].getKey()+"").intValue();
						
						if(new_paydoc_ID == p_doc_ID) {
							paydocTypeField.setSelectedIndex(i);
							pay_c_doctype_id=new_paydoc_ID;
							
						}
					}
					
				}
			}			
		}
		//======by ayesha
		else if(source == instrumentField) {
			
			ListItem listItembankAcc = instrumentField.getSelectedItem();
			Object bankAccFieldvalue =null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			ad_ref_List_ID=0;

			if (listItembankAcc != null)
			{
				bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
				bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
				ad_ref_List_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
			}
			//=======
			C_Bank_Account_ID=0;
			KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();
			bankAccField.removeAllItems();
			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
			{
				bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);			
			}
		}
		else if (source == paydocTypeField)
		{
			pay_c_doctype_id=0;
			ListItem listitemBPartner = paydocTypeField.getSelectedItem();
			KeyNamePair BPartnerFieldKeyNamePair = null;
			Object BPartnerFieldvalue=null;
			
			if (listitemBPartner != null)
			{
				BPartnerFieldKeyNamePair = (KeyNamePair)listitemBPartner.getValue();
				BPartnerFieldvalue= BPartnerFieldKeyNamePair.getKey();
				pay_c_doctype_id=Integer.valueOf( BPartnerFieldvalue+"").intValue();
			}
		}
		else if (source == bankAccField){

			ListItem listItembankAcc = bankAccField.getSelectedItem();
			Object bankAccFieldvalue =null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			C_Bank_Account_ID=0;

			if (listItembankAcc != null)
			{
				bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
				bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
				C_Bank_Account_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
			}
			//===============branch
			BranchNameLabel.setValue("");
			if(C_Bank_Account_ID >0) {
				MBankAccount ba = MBankAccount.get(Env.getCtx(), C_Bank_Account_ID);
				if(ba.getBBAN() != null) {
					BranchNameLabel.setValue(""+ba.getBBAN());
				}			
			}	
		}
		else if (source == chargeField){

			ListItem listItemCharge = chargeField.getSelectedItem();
			Object ChargeFieldvalue =null;
			KeyNamePair ChargeFieldvalueKeyNamePair = null;
			C_Charge_ID=0;

			if (listItemCharge != null)
			{
				ChargeFieldvalueKeyNamePair = (KeyNamePair)listItemCharge.getValue();
				ChargeFieldvalue= ChargeFieldvalueKeyNamePair.getKey();
				C_Charge_ID=Integer.valueOf( ChargeFieldvalue+"").intValue();				
			}			
		}
		else if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//enableOK();
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			isCheck();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}		
	}
	
	private int getAPPayID() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			int c_doc_ID=0;
			String sql = ""
				+"SELECT C_Doctype_ID,name  FROM  C_Doctype  " +
						" WHERE  isActive='Y' and AD_Client_ID="+AD_Client_ID
						+"and docbasetype in ('APP') ORDER BY name";	
						
			
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					c_doc_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return c_doc_ID;
		
	}
	private int getARPayID() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			int c_doc_ID=0;
			String sql = ""
				+"SELECT C_Doctype_ID,name  FROM  C_Doctype  " +
						" WHERE  isActive='Y' and AD_Client_ID="+AD_Client_ID
						+"and docbasetype in ('ARR') ORDER BY name";	
						
			
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					c_doc_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return c_doc_ID;
		
	}

	public void  addReqList()
	{
		
		if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}

		if(m_reqUOMList.size() != 0)
		{
			m_reqUOMList.clear();
		}
		if(EmpListPanel !=null)
		{
			EmpListPanel.getChildren().clear();
		}
		if(productRow != null)
		{
			productRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}	
	
		m_orderLineList.clear();
		m_reqProdList.clear();
		m_reqUOMList.clear();
		m_reqQtyList.clear();
		m_reqPriceList.clear();
		m_chargeList.clear();
		
		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Delete");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Segment");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Department");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);

		t=new Label("Charge Name");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,4);
		
		t=new Label("Quantity");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Price");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Amount");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		//01-11-2020
		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.appendChild(productLayout);
		EmpListPanel.setStyle("height:98%; width:100%; overflow:auto");
		EmpListPanel.setVisible(true);
		productLayout.setVisible(true);
		form.appendChild(grpSelectProd);

	}
	
	private void addDisplayOrder(int sl,MOrderLine line)
	{
		
	}
	
	private void addDisplay(int sl,BigDecimal qty,BigDecimal stprice, int segment_ID, int function_ID)
	{		
		productRow =productRows.newRow();

		if(sl%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);	
		m_selectionList.add(db);
		productRow.appendCellChild(db,1);
		
		if(segment_ID >0) {
			MActivity seg = new MActivity(Env.getCtx(),segment_ID, null);
			Label t= new Label(""+seg.getName() );
			productRow.appendCellChild(t,2);
		}else {
			Label t= new Label("");
			productRow.appendCellChild(t,2);
		}
		m_segmentList.add(segment_ID);
		
		if(function_ID > 0) {
			MElementValue funct =new MElementValue(Env.getCtx(), function_ID, null);
			Label t= new Label(""+funct.getName() );
			productRow.appendCellChild(t,2);			
		}else {
			Label t= new Label("");
			productRow.appendCellChild(t,2);
		}
		functionList.add(function_ID);
		
		MCharge ch=new MCharge(Env.getCtx(),C_Charge_ID,null);
		Label cName = new Label(""+ch.getName());
		productRow.appendCellChild(cName,4);
				
		WNumberEditor rqtyField =  new WNumberEditor("rqtyField", false, false, true, DisplayType.Quantity, "");
		rqtyField.setReadWrite(false);
		productRow.appendCellChild(rqtyField.getComponent(),2);
		rqtyField.setValue(qty);
		ZKUpdateUtil.setWidth(rqtyField.getComponent(), "100%");
		
		WNumberEditor rPriceField =  new WNumberEditor("rPriceField", false, false, true, DisplayType.Amount, "");
		productRow.appendCellChild(rPriceField.getComponent(),2);
		rPriceField.setReadWrite(false);
		rPriceField.setValue(stprice);
		ZKUpdateUtil.setWidth(rPriceField.getComponent(), "100%");

		WNumberEditor rAmountField =  new WNumberEditor("rAmountField", false, false, true, DisplayType.Amount, "");
		BigDecimal Amount=stprice.multiply(qty);
		productRow.appendCellChild(rAmountField.getComponent(),2);
		ZKUpdateUtil.setWidth(rAmountField.getComponent(), "100%");
		rAmountField.setValue(Amount);
		amountList.add(rAmountField);
		rAmountField.setReadWrite(false);
		 
		m_orderLineList.add(0);
		m_reqQtyList.add(rqtyField);
		m_reqPriceList.add(rPriceField); 
		m_chargeList.add(C_Charge_ID);
		
		totalAmt= totalAmt.add(Amount);
	}
	
	public void  addReqList1()
	{
		if(EmpListPanel !=null)
		{
			EmpListPanel.getChildren().clear();
		}
		if(LeaveColRow != null)
		{
			LeaveColRow.getChildren().clear();
		}
		if(productRow != null)
		{
			productRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}	
		
		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Delete");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Segment");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Department");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);

		t=new Label("Charge Name");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,4);
		
		t=new Label("Quantity");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Price");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Amount");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		
		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.appendChild(productLayout);
		EmpListPanel.setStyle("height:98%; width:100%; overflow:auto");

	}
	private void addDisplay1(int sl,WNumberEditor rqtyField,WNumberEditor stpriceField,
			Checkbox db, int charge_ID, int segment_ID, int function_ID)
	{
		productRow =productRows.newRow();
		if(sl%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
				
		productRow.appendCellChild(db,1);
		
		if(segment_ID >0) {
			MActivity seg = new MActivity(Env.getCtx(),segment_ID, null);
			Label t= new Label(""+seg.getName() );
			productRow.appendCellChild(t,2);
		}else {
			Label t= new Label("");
			productRow.appendCellChild(t,2);
		}
		
		if(function_ID > 0) {
			MElementValue funct =new MElementValue(Env.getCtx(), function_ID, null);
			Label t= new Label(""+funct.getName() );
			productRow.appendCellChild(t,2);			
		}else {
			Label t= new Label("");
			productRow.appendCellChild(t,2);
		}
		
		MCharge ch=new MCharge(Env.getCtx(),charge_ID,null);
		Label	cName = new Label(""+ch.getName());
		productRow.appendCellChild(cName,4);
		
		BigDecimal Qty=(BigDecimal)rqtyField.getValue();
		BigDecimal Price=(BigDecimal)stpriceField.getValue();//stprice.setScale(2, BigDecimal.ROUND_HALF_UP);
		
		BigDecimal Amount=Price.multiply(Qty);

		productRow.appendCellChild(rqtyField.getComponent(),2);
		ZKUpdateUtil.setWidth(rqtyField.getComponent(), "100%");
		rqtyField.setReadWrite(false);
	//	productRow.appendChild(new Label(""+Price));
		
		productRow.appendCellChild(stpriceField.getComponent(),2); 
		stpriceField.setReadWrite(false);
		ZKUpdateUtil.setWidth(stpriceField.getComponent(), "100%");
		
		Label amountLabel = new Label(""+Amount.setScale(2, BigDecimal.ROUND_HALF_UP));
		//productRow.appendChild(amountLabel);
		WNumberEditor stpriceField2 =  new WNumberEditor("stpriceField2", false, false, true, DisplayType.Amount, "");
		stpriceField2.setValue(Amount);
		stpriceField2.setReadWrite(false);
		productRow.appendCellChild(stpriceField2.getComponent(),2);
		ZKUpdateUtil.setWidth(stpriceField2.getComponent(), "100%");
		
		totalAmt=totalAmt.add(Amount);
		
	}
	
	private BigDecimal getAvlQty(int prod_id){

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty=Env.ZERO;

		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
				" FROM  m_warehouse w "+
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) "+
				" JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +prod_id +
				//" AND l.M_Warehouse_ID="+m_Warehouse_ID+
				" and s.qtyonhand > 0 "
				);

		System.out.println("checkAvlQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
          		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					avlQty=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlQty;
	
	}
	//08-11-20
	private int  getDocType_ID(int AD_Org_ID){
		
		int docType_ID=0;
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		sql.append(
				"SELECT C_DocType_ID FROM C_DocType WHERE AD_Org_ID="+AD_Org_ID
				+" and (name like 'Standard Order%' and name not like 'Standard Order Replace') and isActive='Y' ");;

		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				docType_ID=rs.getInt(1);

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		
		return docType_ID;
	}
	///08-11-2020
	
	private void isCheck()
	
	{
		
		if(AD_Org_ID <= 0){
			
			FDialog.error(m_WindowNo, form, "Error", "Please Select Organization.");
			return;
		}
		if(C_BPartner_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Please Select BPartner.");
			return;
		}
		m_priceList_ID= getSalesPricelistID("Sales");
		if(m_priceList_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Please Select PriceList.");
			return;
		}
		
		if(location_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error", "Please Select Location.");
			return;
		}
		
		c_doctype_id = getDocType_ID("AR Invoice");
		if(c_doctype_id <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Document Type.");
			return;
		}
		
		if(dateInvoicedField.getValue() == null){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Invoice Date.");
			return;
		}
		
		if(m_chargeList != null && m_chargeList.size() > 0){
			
		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}
		
		int C_Tax_ID=getTaxLists(AD_Org_ID);
		
		if(C_Tax_ID <= 0){
			//FDialog.error(m_WindowNo, form, "Error", "No Tax Found. ");
			//return;
		}
		
		pay_c_doctype_id = getDocType_ID("AR Receipt");		
		if(pay_c_doctype_id <=0   && !isSelectionSelected(isProvisionfield) ) {
			FDialog.error(m_WindowNo, form, "Error", "Select Payment Document.");
			return;			
		}
		
		Bank_C_Doctype_ID= getBankDoctype_ID();
		
		if(Bank_C_Doctype_ID <=0) {
			FDialog.error(m_WindowNo, form, "Error", "bank Doctype not found.");
			return;			
		}
		
		//if(pay_c_doctype_id>0) {
			
			MDocType pdoc=new MDocType(Env.getCtx(),pay_c_doctype_id,null);
			MDocType doc=new MDocType(Env.getCtx(),c_doctype_id,null);
			
			if(pay_c_doctype_id > 0 && pdoc.getDocBaseType().equals("APP") && doc.getDocBaseType().equals("ARI") ){
				FDialog.error(m_WindowNo, "Sales Invoice not allowed in AP Payment.");
				return;
			}
			if(pay_c_doctype_id > 0 && pdoc.getDocBaseType().equals("ARR") && doc.getDocBaseType().equals("API") ){
				FDialog.error(m_WindowNo, "Sales Invoice not allowed in AP Payment.");
				return;
			}
			
			if(datePayField.getValue() == null  && !isSelectionSelected(isProvisionfield) ){
				FDialog.error(m_WindowNo, form, "Error", "Please Select Collection Date.");
				return;
			}
			
			if(ad_ref_List_ID<=0 && !isSelectionSelected(isProvisionfield) ) {
				FDialog.error(m_WindowNo, form, "Error", "Please Select Instr Type.");
				return;
			}
			if(C_Bank_Account_ID<=0 && !isSelectionSelected(isProvisionfield) ) {
				FDialog.error(m_WindowNo, form, "Error", "Please Select Bank.");
				return;
			}
		//}
		
		String req_ids="";
		String givenMovementList_msg="<b><font size=1>Confirm Invoice.</font></b>";
		givenMovementList_msg=givenMovementList_msg+"<br>" +
				"<table border='1'>" +
					"<tr>" +
					    "<td BGCOLOR='#C0C0C0'><font size=1>Charge</font></td>"+
						"<td BGCOLOR='#33ccff'><font size=1>Quantity</font></td>" +
						"<td BGCOLOR='#33ccff'><font size=1>Price</font></td>" +
					"</tr>";
		BigDecimal totalAmt=Env.ZERO;
		for (int i = 0; i < m_selectionList.size(); i++){

			WNumberEditor rqtyField=(WNumberEditor)m_reqQtyList.get(i);
			BigDecimal qty=(BigDecimal)rqtyField.getValue();
			
			WNumberEditor stpriceField=(WNumberEditor)m_reqPriceList.get(i); //11-11-2020
			BigDecimal price=(BigDecimal)stpriceField.getValue();
			
			int charge_ID = (Integer)m_chargeList.get(i);
			MCharge ch= new MCharge(Env.getCtx(),charge_ID,null);
				
			if(qty.compareTo(Env.ZERO) <= 0){
				FDialog.error(m_WindowNo, form, "Error", "Qty must be greater than ZERO. Charge : "+ch.getName());
				return;
			}
			if(price.compareTo(Env.ZERO) <= 0){
				FDialog.error(m_WindowNo, form, "Error", "Qty must be greater than ZERO. Charge : "+ch.getName());
				return;
			}
			totalAmt=totalAmt.add(price);
			givenMovementList_msg=givenMovementList_msg+"" +
						"<tr>" +
						"<td><font size=-2>"+ch.getName()+"</font></td>" +
						"<td><font size=-2>"+qty+"</font></td>" +
						"<td><font size=-2>"+price+"</font></td>" +
					    "</tr"
					    + ">";							
		}
		givenMovementList_msg=givenMovementList_msg+"" +
				"<tr>" +
				"<td><font size=-2></font></td>" +
				"<td><font size=-2>Total</font></td>" +
				"<td><font size=-2>"+totalAmt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
			    "</tr"
			    + ">";	
		givenMovementList_msg=givenMovementList_msg+"</table>";
		givenMovementList_msg=givenMovementList_msg+"<table>";
		
		/*boolean ask=FDialog.ask(m_WindowNo, form,givenMovementList_msg);
		if(ask)
		{	
			cmd_save();
		}	
		*/
		try {
			FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try 
							{
								cmd_save();
							} 
							catch (Exception e) {
							// TODO: handle exception
							}
						}
				}
			});
		} catch (Exception e1) {
			// TODO: handle exception
		}
	}

	private int getSalesPricelistID(String name) {
		int pricelist_ID=0; 
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " SELECT M_PriceList_ID FROM M_PriceList "
				+ " WHERE name = '"+name+"' "
				+ "AND AD_Client_ID ="+AD_Client_ID
						+ " and isActive ='Y' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				pricelist_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return pricelist_ID;
	}

	private int getBankDoctype_ID() {
		
		int doc_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql="SELECT C_DocType_ID FROM C_DocType WHERE C_DocType.DocBaseType = 'CMB' "
				+ "AND AD_Client_ID ="+AD_Client_ID;
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				doc_ID=rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return doc_ID;
		
	}

	private void cmd_save() {
		// TODO Auto-generated method stub
		
		Boolean IsCommit = true;
		info="";
		
		String invNo="";
		//Timestamp DateDoc=(Timestamp)dateDocField.getValue();
		Timestamp DateInv=(Timestamp)dateInvoicedField.getValue();
		//int c_order_id=(int)orderNoSearch.getValue();
		int priceList_ID=0;
		boolean isInvoiceCreated=false;
		boolean isCommit=true;
		BigDecimal TotalQty=Env.ZERO;
		BigDecimal TotalSalesQty=Env.ZERO;
		String productName="";
		MProduct product1=null;
		Savepoint sp1=null;
		boolean IsSOTrx=true;
		MDocType dt = new MDocType(Env.getCtx(),c_doctype_id,null);
		if(dt.getDocBaseType().equals("API"))
			IsSOTrx=false;

		try
		{
			trx = Trx.get(Trx.createTrxName("WCreateInvoiceForm"), true);
			System.out.println("WCreateInvoiceForm.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      //validations
			boolean isAtLeastOneSelected=false;
			String description="";
			MOrder mOrder=null;
			String InvDocNo_str=""; 
			BigDecimal grandTotal=Env.ZERO;
	      	if(trx.isActive())
			{	      		
	      		set_TrxName(trx.getTrxName());
	      		description = (String)descriptiont.getValue();
	      		MInvoice inv= null;
	      		if(m_selectionList != null && m_selectionList.size() > 0){
	      			inv=new MInvoice(Env.getCtx(), 0, get_TrxName());	      			
	      			inv.setAD_Org_ID(AD_Org_ID);	
	      			inv.setIsSOTrx(IsSOTrx); 
	      			inv.setC_BPartner_ID(C_BPartner_ID);
	      			inv.setDocStatus(inv.DOCSTATUS_Drafted);
	      			inv.setDocAction(inv.DOCACTION_Complete);
	      			inv.setM_PriceList_ID(m_priceList_ID);
	      			inv.setDateAcct(DateInv);
	      			inv.setDateInvoiced(DateInv);
	      			inv.setC_DocType_ID(c_doctype_id);
	      			//inv.setSY_Loan_ID(SY_Loan_ID);
	      			if(description != null && !description.equals("null"))
	      				inv.setDescription(description);
	      			if(AD_User_ID == 0)
  						inv.setAD_User_ID(1000000);
  					else
  						inv.setAD_User_ID(AD_User_ID);
	      			inv.setC_Currency_ID(322);
	      			inv.setUser2_ID(location_ID);
	      			
	      			boolean isSaveInv=inv.save();
	      			int mSInvId=inv.get_ID();

	      			if(!isSaveInv)
	      			{
	      				isCommit=false;
	      				info=info+"Sales Invoice not saved";
	      			}
	      			else
	      			{
	      				String sms="";
	      				isInvoiceCreated=true;
	      				mSInvId=inv.get_ID();
	      				InvDocNo_str=inv.getDocumentNo();
	      				sms=InvDocNo_str+" Invoice Id:"+mSInvId;
	  					invNo=InvDocNo_str;
	  					
	      			}	

	      			int invlLineNo=10;
	      			BigDecimal totalInvAmt=Env.ZERO;

	      			for (int i = 0; i < m_selectionList.size() && (IsCommit == true); i++)
	      			{
	      				int C_OrderLine_ID = (Integer)m_orderLineList.get(i);
	      				int charge_ID =(Integer)m_chargeList.get(i);
						WNumberEditor rqtyField=(WNumberEditor)m_reqQtyList.get(i);
						BigDecimal qty=(BigDecimal)rqtyField.getValue();
						MCharge ch=new MCharge(Env.getCtx(),charge_ID,null);

						WNumberEditor stpriceField=(WNumberEditor)m_reqPriceList.get(i);
						BigDecimal price=(BigDecimal)stpriceField.getValue();
						
						int seg_ID=(Integer)m_segmentList.get(i);
						int function_ID=(Integer)functionList.get(i);
						
 					
	      				MInvoiceLine mInvoiceLine=new MInvoiceLine(Env.getCtx(),0,get_TrxName());
	      				boolean isSave_InvLine=false;
	      				
	      				mInvoiceLine.setC_Invoice_ID(mSInvId);
	      				mInvoiceLine.setC_Charge_ID(charge_ID);
	      				mInvoiceLine.setQtyInvoiced(qty);
	      				mInvoiceLine.setQtyEntered(qty);
	      				mInvoiceLine.setPriceActual(price);
	      				mInvoiceLine.setPriceEntered(price);
	      				mInvoiceLine.setPriceList(price);
	      				mInvoiceLine.setPriceLimit(price);
	      				mInvoiceLine.setLine(invlLineNo);
	      				mInvoiceLine.setC_OrderLine_ID(C_OrderLine_ID);
	      				
	      				mInvoiceLine.setC_Activity_ID(seg_ID);
						mInvoiceLine.setUser1_ID(function_ID);		
						
	      				isSave_InvLine=mInvoiceLine.save();
	      				
	      				if(!isSave_InvLine){
  							info=info+"Invoice Line Not Saved for Charge : "+ch.getName();
  	  						IsCommit = false;
  						} 			
	      				invlLineNo=invlLineNo+10;

	      			}
	      			if(isCommit){
	      				boolean isProcessed=inv.processIt(inv.DOCACTION_Complete);
	      				if(isProcessed == false){
							info=info+"<br><font color=red> @ERROR@ Invoice No : "+invNo+" can not be completed.</font>";
							IsCommit=false;
						}else {
							if(!inv.save()) {
								
								info=info+"<br><font color=red> @ERROR@ Invoice No : "+invNo+" can not be completed.</font>";
								IsCommit=false;
							}else {
								info = "Save Successfully. Invoice No : "+invNo;
							}
						}
	      			}
				
	      		}
	      		
	      		//=================payment by ayesha	      		
	      		if(!isSelectionSelected(isProvisionfield)) {
	      		MDocType pdoc=new MDocType(Env.getCtx(),pay_c_doctype_id,null);
    			MDocType doc=new MDocType(Env.getCtx(),c_doctype_id,null);
    			
    			if(pdoc.getDocBaseType().equals("APP") && doc.getDocBaseType().equals("ARI") ){
    				FDialog.error(m_WindowNo, "Sales Invoice not allowed in AP Payment.");
    				return;
    			}
    			if(pdoc.getDocBaseType().equals("ARR") && doc.getDocBaseType().equals("API") ){
    				FDialog.error(m_WindowNo, "Sales Invoice not allowed in AP Payment.");
    				return;
    			}
    			
    			if(datePayField.getValue() == null && !isSelectionSelected(isProvisionfield) ){
    				FDialog.error(m_WindowNo, form, "Error", "Please Select Payment Date.");
    				return;
    			}
    			Timestamp Datepay=(Timestamp)datePayField.getValue();
				MRefList ref = new MRefList(Env.getCtx(), ad_ref_List_ID, null);

    			MPayment pay=new MPayment(Env.getCtx(), 0, get_TrxName());
				pay.setAD_Org_ID(AD_Org_ID);	
				//pay.setIsReceipt(IsReceipt);
				pay.setC_DocType_ID(pay_c_doctype_id);
				pay.setC_BPartner_ID(C_BPartner_ID);
				pay.setDocStatus(pay.DOCSTATUS_Drafted);
				pay.setDocAction(pay.DOCACTION_Complete);
				pay.setDateAcct(Datepay);
				pay.setDateTrx(Datepay);
				//if(C_Activity_ID > 0)
					//pay.setC_Activity_ID(C_Activity_ID); 
				pay.setC_BankAccount_ID(C_Bank_Account_ID);
				pay.setAD_OrgTrx_ID(AD_Org_ID); 
				pay.setDescription("Auto Created From Invoice");
				pay.setC_Currency_ID(322); //BDT
				pay.setPayAmt(inv.getGrandTotal());
				//pay.setR_PnRef_DC(accPay+"-"+payTo);
				//pay.setScrollNo(scrollno);
				pay.setC_Invoice_ID(inv.getC_Invoice_ID());
				//pay.setWriteOffAmt(writeOffAmt);
				//pay.setOverUnderAmt(overUnderPayAmt);
				pay.setTenderType(ref.getValue());//TenderType);
				//pay.setReferenceNo(ReferenceNo);
				//pay.setC_Bank_ID(C_bank_ID);
				//pay.setBranch(Branch);
				//pay.setInstrumentDate(InstrumentDate);
				if(description != null && !description.equals("null"))
      				pay.setDescription(description);
				boolean isSaveSO=pay.save();
				int paymentId=pay.get_ID();
				
				if(!isSaveSO)
				{
					isCommit=false;
					info=info+"\n<font color=red size=3>Error : Payment not saved.<font>";
				}
				else
				{
					
				}
								
				boolean isProcessed=false;
				if(isCommit !=false){
					isProcessed=pay.processIt(pay.DOCACTION_Complete);
					if(isProcessed && isCommit !=false)
					{
						boolean isInvSave=pay.save();
						if(!isInvSave)
						{
							isCommit=false;
							info=info+"\n<font color=red size=3>Error : Payment  Not Saved.\n";
						}else {
							info=info+"\nPayment: "+pay.getDocumentNo()+" Saved.\n";

						}
					}
					else{
						isCommit=false;
						info=info+"\n<font color=red size=3>Error : Payment :"+pay.getDocumentNo()+" Not In Progress.\n";
					}
					
				}
	    		
				int line=0;
				//==========reconcile
				MBankStatement from = new MBankStatement(Env.getCtx(), 0, get_TrxName());
    		//	from.setStatementDate (new Timestamp(System.currentTimeMillis()));	// @Date@
    			from.setStatementDate (Datepay);	// @Date@
    			from.setDocAction (from.DOCACTION_Complete);	// CO
    			from.setDocStatus (from.DOCSTATUS_Drafted);	// DR
    			from.setC_DocType_ID(Bank_C_Doctype_ID);
    			from.setBeginningBalance(Env.ZERO);
    			from.setStatementDifference(Env.ZERO);
    			from.setEndingBalance (Env.ZERO);
    			from.setIsApproved (false);	// N
    			from.setIsManual (true);	// Y
    			from.setPosted (false);	// N
    			from.setProcessed (false);
    			from.setC_BankAccount_ID(C_Bank_Account_ID);
    			from.setName(from.getStatementDate().toString());
    			//from.setDateAcct(new Timestamp(System.currentTimeMillis()));
    			from.setDateAcct(Datepay);
    			if(description != null && !description.equals("null"))
    				from.setDescription(description);

    			if(!from.save()) {
    				IsCommit=false;
    				info=info+"Bank Statment not saved;";
    				
    			}else {
				
    				MBankStatementLine toLine = new MBankStatementLine(from);
					toLine.setPayment(new MPayment(Env.getCtx(), pay.getC_Payment_ID(), get_TrxName()));
					if(!toLine.save()) {
	    				IsCommit=false;
	    				info=info+"Bank Statment Line not saved;";	    				
	    			}else {
	    				line++;	    				
	    			}								
    			}
    			
    			//====complete
    			if(IsCommit && from !=null && line>0) {
    				
    				boolean isprocessed = from.processIt(from.DOCACTION_Complete);
    				
    				if(isprocessed==false) {
    					IsCommit=false;
	    				info=info+"Bank Statment not completed; "+from.getProcessMsg()+"\n";	    				
    					
    				}else {
    					if(!from.save()) {
    	    				IsCommit=false;
		    				info=info+"Bank Statment not completed; "+from.getProcessMsg()+"\n";
    	    				
    	    			}else {
    	    				//cnt++;
    	    				info=info+"\nBank Statement: "+from.getDocumentNo();
    	    			}
    					
    				}	    				
    			}
	      		//================end	      			      		

				}
    			
		      	if (IsCommit == true)
				{
					trx.commit();
					//info = "Save Successfully. Invoice No : "+invNo;
					FDialog.info(m_WindowNo, form, "Message", info);
					//SessionManager.getAppDesktop().closeActiveWindow();
					clearAll();
				}
				else
				{
					System.out.println(":========Transaction rollbacking start=============");
					try{
						trx.rollback();
						info = info+ " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info);
					}
					catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
					}
				}
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
			try{
				trx.rollback();
				info = info+" Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info);
			}
			catch (Exception e1) {
				System.out.println("trx Rollback Excep"+ e1.getMessage());
			}
			System.out.println("trx Rollback Excep"+ e.getMessage());
		}
		finally
		{
			if(trx != null)
		    {
	        	trx.close();
	     		trx = null;
		    }
		}
	}	

	/*private int getSupervisor_ID(){
		int supervisor_ID=0; 
		String sql = "SELECT supervisor_ID FROM T_DocWiseSupervisor "
				+ " WHERE AD_User_ID= "+AD_User_ID
				+ " AND C_Doctype_ID="+c_doctype_id;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				supervisor_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return supervisor_ID;
	}*/
	
	private int getAD_Process_ID(){
		int AD_Process_ID=0; 
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process Requisition' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Process_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return AD_Process_ID;
	}
	
	private int getAD_WorkFlow_ID(){
		int AD_WorkFlow_ID=0;
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Requisition' " ;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_WorkFlow_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return AD_WorkFlow_ID;
	}
	
	private void cmd_selection(Object source) {
		// TODO Auto-generated method stub

		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				System.out.println(selected);
				if(selected == true)
				{
					String givenMovementList_msg="<font color=blue face=verdana> Do You Want To Delete ??</font>";
					//boolean ask=FDialog.ask(m_WindowNo, form, givenMovementList_msg);	
					/*if(ask){
						m_selectionList.remove(i);
						m_reqProdList.remove(i);
						m_reqQtyList.remove(i);
						m_reqUOMList.remove(i);
						m_reqPriceList.remove(i);
						m_orderLineList.remove(i);
						addReqList1();
						for (int j = 0; j < m_selectionList.size(); j++){
							int sl=j+1;
							int prod_id=(Integer)m_reqProdList.get(j);
							int uom_ID=(Integer)m_reqUOMList.get(j);
							WNumberEditor rqtyField=(WNumberEditor)m_reqQtyList.get(j);
							Checkbox db=(Checkbox)m_selectionList.get(j);
							//stprice = (BigDecimal)stpriceField.getValue();
							WNumberEditor stpriceField=(WNumberEditor)m_reqPriceList.get(j);//11-11-2020
							
							addDisplay1(sl,prod_id,uom_ID,rqtyField,stpriceField,db);
						}
						 
					}
					*/
					int loc=i;
					try {
						FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{

										m_selectionList.remove(loc);
										m_reqQtyList.remove(loc);
										m_reqPriceList.remove(loc);
										m_segmentList.remove(loc);
										functionList.remove(loc);
										addReqList1();
										totalAmt = Env.ZERO;
										for (int j = 0; j < m_selectionList.size(); j++){
											int sl=j+1;
											int charge_ID= (Integer) m_chargeList.get(j);
											WNumberEditor rqtyField=(WNumberEditor)m_reqQtyList.get(j);
											Checkbox db=(Checkbox)m_selectionList.get(j);
											//stprice = (BigDecimal)stpriceField.getValue();
											WNumberEditor stpriceField=(WNumberEditor)m_reqPriceList.get(j);//11-11-2020
											int seg_ID=(Integer)m_segmentList.get(j);
											int function_ID=(Integer)functionList.get(j);
											addDisplay1(sl,rqtyField,stpriceField,db,charge_ID, seg_ID,function_ID);
										}
										TotalField.setValue(df.format(totalAmt));
									
									}
							}
						});
					} catch (Exception e1) {
						// TODO: handle exception
					}
				}
			}
		}
		
		if(source == isProvisionfield) {
			
			datePayField.setReadWrite(!isSelectionSelected(isProvisionfield));
			instrumentField.setEnabled(!isSelectionSelected(isProvisionfield));
			bankAccField.setEnabled(!isSelectionSelected(isProvisionfield));
			crow1.setVisible(!isSelectionSelected(isProvisionfield));
			
			
			if(isSelectionSelected(source)) {
				grpSelectProd.setTop("30%");
			}else {
				grpSelectProd.setTop("35%");
			}
		}					
	}
	
	private void clearAll(){			
			c_currency_id=0;
            c_doctype_id=0;
            C_BPartner_ID=0;
            m_priceList_ID=0;
			//productSearch.setValue(null);
            docTypeField.setValue(null);
            dateInvoicedField.setValue(null);
            priceListField.setValue(null);
            BPartnerField.setValue(null);
			qtyField.setValue(Env.ONE);
			avlQtyField.setValue("");
			stpriceField.setValue(null);
			paydocTypeField.setValue(null);
			pay_c_doctype_id=0;
			datePayField.setValue(null);
			C_Bank_Account_ID=0;
			bankAccField.setValue(null);
			ad_ref_List_ID=0;
			instrumentField.setValue(null);
			SY_Loan_ID=0;
			LoanListField.setValue(null);
			descriptiont.setValue("");
			//isProvisionfield.setSelected(false);
			isProvisionfield.setSelected(true);
			addReqList();
			
			LocationField.setValue(null);
			location_ID=0;
			TotalField.setValue("");			
		}
	
	/**
	 * 	Is Selection Selected
	 *	@param source CheckBox or RadioButton
	 *	@return true if selected
	 */
	
	private boolean isSelectionSelected (Object source)
	{
		boolean retValue = false;
		
		if (source instanceof Checkbox)
			retValue = ((Checkbox)source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio)source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);
		
		return retValue;
	}	//	isSelected
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	private String			m_trxName = null;
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
	
	//======by ayesha
	
	private KeyNamePair[] getBankAcc()
	{
		String extq="";
		if(ad_ref_List_ID>0) {
			MRefList ref = new MRefList(Env.getCtx(), ad_ref_List_ID, null);
			if(ref.getName().toLowerCase().equals("cash")) {
				extq=extq+" and b.isCash ='Y' ";
			}else {
				extq=extq+" and b.isCash ='N' ";
			}
		}
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,"
				//+ "b.name||'-'||accountno as bankAcc "
				+ " ba.name  as bankAcc "
				+ " from C_BankAccount ba "
				+" join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " where ba.ad_client_id="+AD_Client_ID+" and ba.AD_Org_ID="+AD_Org_ID
				//+ " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+extq
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getPayDocType() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"SELECT C_Doctype_ID,name  FROM  C_Doctype  " +
					" WHERE  isActive='Y' and AD_Client_ID="+AD_Client_ID
					+"and docbasetype in ('APP','ARR') ORDER BY name";	
					
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}
	private KeyNamePair[] getRef()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.AD_Ref_List_ID, ls.name "
				+ " from AD_Ref_List ls "
				+ "join AD_Reference ref on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
				+"  where  ls.AD_Reference_ID=214 and ls.isactive ='Y' ";
				//+ " and ba.M_Warehouse_ID="+M_Warehouse_ID
				//+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql,true);
	}

	private KeyNamePair[] getCharge()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select c.C_Charge_ID,c.name "
				+ " from C_Charge c "
				//+ " JOIN C_ChargeType ct ON (ct.C_ChargeType_ID = c.C_ChargeType_ID) "
				+ " where "//lower(ct.name) like '%advance%' "
			//	+ " and "
				+ "c.ad_client_id="+AD_Client_ID+" order by c.name ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private int  getDocType_ID(String name){
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int docType_ID=0;
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		sql.append(
				"SELECT C_DocType_ID "
				+ " FROM C_DocType WHERE name = '"+name+"' "
				+" and ad_client_id= "+AD_Client_ID
				+ " and isActive='Y' ");

		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				docType_ID=rs.getInt(1);

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		
		return docType_ID;
	}

	private KeyNamePair[] getLocation() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User2_ID from T_Location where "
				+ "isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID
				;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_ElementValue_ID in( select User2_ID  "
					+ "      from  T_Location where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID +""
							+ " and ad_org_ID = "+AD_Org_ID+" ) ";
		}
		
		
		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + //value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n" + 
				"AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U2' AND ase.AD_Client_ID="+AD_Client_ID+") "
						+ extq;	
					
		return DB.getKeyNamePairs(sql, true);
	}
	
	DecimalFormat df = new DecimalFormat("#,###.##");
	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalCrAmt = Env.ZERO;
	BigDecimal totalDrAmt = Env.ZERO;
	private Label TotalLabel = new Label("Total");
	private Label TotalField = new Label();
	private Label TotalDrField = new Label();
	private Label TotalCrField = new Label();
	
	private void addtotalpanel() {
		if (TotalRows != null) {
			TotalRows.getChildren().clear();
		}
		if (TotalRow != null) {
			TotalRow.getChildren().clear();
		}
		if (TotalListPanel != null) {
			TotalListPanel.getChildren().clear();
		}
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 13);
		//TotalRow.appendCellChild(TotalDrField.rightAlign(), 2);
		//TotalRow.appendCellChild(TotalCrField.rightAlign(), 2);
		TotalRow.appendCellChild(TotalField.rightAlign(), 2);
		TotalField.setStyle("font-weight: bold");
		TotalDrField.setStyle("font-weight:bold;");
		TotalCrField.setStyle("font-weight:bold;");
		
	}
	
	
	private KeyNamePair[] getActivity() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		boolean isaccess = false;
		String sql1 = "select C_Activity_ID from T_Segment "
				+ "where isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_Activity_ID in( select C_Activity_ID  "
					+ "      from  T_Segment where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID 
					+ " and ad_org_ID = "+AD_Org_ID
					+" ) ";
		}
		
		
		
		String sql = "" + "SELECT C_Activity_ID,name "
				+ " FROM  C_Activity  " 
				+ " WHERE  isActive='Y' and AD_Client_ID=" + AD_Client_ID 
				+" and (AD_Org_ID = " + AD_Org_ID+" or AD_Org_ID=0)"
				+ extq	
				+ " ORDER BY name";

		return DB.getKeyNamePairs(sql, true);
	}
		
	/**
	 * 	Get Array of getDocType
	 *	@return DocType
	 */
	private KeyNamePair[] getfunction()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User1_ID from T_Function where "
				+ "isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID
				;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_ElementValue_ID in( select User1_ID  "
					+ "      from  T_Function where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID +""
							+ " and ad_org_ID = "+AD_Org_ID+" ) ";
		}
		
		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + //value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n" + 
				"AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U1' AND ase.AD_Client_ID="+AD_Client_ID+")"
						+ extq
						+ " ";	
					
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getDocType
	
	//end
}
