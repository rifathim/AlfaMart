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
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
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
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBPartnerLocation;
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
import org.sysnova.general.model.MInvoiceExt;
import org.sysnova.model.MPaymentExt;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

/*********************16-01-2022
 * Slary Payment with advance allocation and tax deduction
 * @author Shusmita
 */

public class WInvVendorEntry extends CustomViewFormFactory implements IFormController,EventListener , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public ADForm getForm() {
	return form;
	}
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WInvVendorEntry.class);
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
	
	Label dateInvoicedLabel=new Label("Date");
	private WDateEditor dateInvoicedField =new WDateEditor("dateInvoiced", true, false, true,null);
	
	private Label orgLabel = new Label("Org"); //Organization
	private WEditor orgField;
	private Label orgFieldLabel = new Label("");
	
	private Label BPartnerLabel = new Label("Business Partner");
	//private Listbox BPartnerField = new Listbox();

	WTableDirEditor BPartnerSearchField=null; 
	//10-11-2020
	private Label currencyLabel = new Label("Currency");
	private Listbox currencyField =  new Listbox();
	int c_currency_id = 0;
	
	//09-11-2020
	private Label docTypeLabel = new Label("Document Type");
	private Listbox docTypeField =  new Listbox();
	int c_doctype_id = 0;
		
	private WNumberEditor stpriceField =  new WNumberEditor("priceField", false, false, true, DisplayType.Amount, "");
	Label stpriceLabel=new Label("Value");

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
	
	Label datePayLabel=new Label("Payment Date");
	private WDateEditor datePayField =new WDateEditor("datePay", true, false, true,null);
	
	private Label bankAccLabel = new Label("Account");
	private Listbox bankAccField = new Listbox();
	int C_Bank_Account_ID=0;
	
	int ad_ref_List_ID=0;
	private Label instrumentLabel = new Label("Instr Type");
	private Listbox instrumentField = new Listbox();
	
	int C_Charge_ID=0;
	private Label chargeLabel = new Label("Charge");
	//private Listbox chargeField = new Listbox();
	WTableDirEditor chargeSearchField=null; 

	
	//ArrayList m_chargeList = new ArrayList();
	//ArrayList m_BPList = new ArrayList();
	ArrayList m_detailList = new ArrayList();
	HashMap bpMap=new HashMap();
	
	//int Bank_C_Doctype_ID=0;
	
	private Label LoanListLabel = new Label("Loan No");
	private Listbox LoanListField =  new Listbox();
	int SY_Loan_ID=0;	
	private Groupbox grpProductPanel = new Groupbox();
	Panel productListPanel = new Panel();
	private Textbox descriptiont = new Textbox();
	
	private Label isProvisionLabel = new Label("Is Provision");
	private Checkbox isProvisionfield = new Checkbox();
	
	private Label BranchLabel = new Label("Branch");
	private Label BranchNameLabel = new Label("");
	
	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();
	int C_BP_Group_ID=0;
	
	private Label TotalLabel = new Label("Grand Total");
	private Label TotalField = new Label();
	private Label TotalDrField = new Label();
	private Label TotalCrField = new Label();
	
	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();
	
	Grid TotalLayout = new Grid();
	Rows TotalRows =TotalLayout.newRows();
	Row TotalRow=null;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalCrAmt = Env.ZERO;
	BigDecimal totalDrAmt = Env.ZERO;

	int advPayment_ID=0;
	private Label advPayLabel = new Label("Advance Payment");
	private Listbox advPayField = new Listbox();
	
	private Label isCreditLabel = new Label("Is Credit");
	private Checkbox isCreditField = new Checkbox();
	
	DecimalFormat df = new DecimalFormat("#,###.00");

	private Label locationLabel = new Label("Location");
	private Listbox locationField =  new Listbox();
	int location_ID=0;
	
	private Label functionLabel = new Label("Department");
	private Listbox functionField =  new Listbox();
	int function_ID=0;
	
	Label activityLabel1=new Label("Segment");
	private Listbox activityField1 = new Listbox();
	int Segment_ID=0;
	
	boolean isSCANeeded =false;
	HashMap bpMapSCA=new HashMap();
	int dr_charge_ID=0;
	//end
	//	
	private Label LCRefLabel = new Label("Purchase LC");
	private Listbox LCRefField = new Listbox();
	int LCRef_ID=0;
	
	private Label PIRefLabel = new Label("Proforma Invoice");
	private Listbox PIRefField = new Listbox();
	int piref_ID=0;
	//
	
	// Added By Prova on 01.09.25
	private Label assetLabel = new Label("Asset");
	private WTableDirEditor assetSearch = null;
	int asset_ID=0;
	
	private Label vehicleLabel = new Label("Vehicle");
	private WTableDirEditor vehicleSearch = null;
	int vehicle_info_id=0;
	//
	
	public WInvVendorEntry()
	{	 
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			m_detailList.clear();
			m_selectionList.clear();
			bpMap.clear();
			dynParameter();
			createSelectionPanel();
			form.appendChild(grpSelectionPanel);
			//grpSelectionPanel.setStyle("height:20%;width:100%; left:0%; top:0%;overflow:auto; position:absolute;"); //background:#FAF0E6; 
			
			grpProductPanel.setStyle("height:13%;width:100%; left:0%; overflow:auto; position:absolute;"); //background:#FAF0E6; 
			form.appendChild(grpProductPanel);
	
			Caption caption = new Caption("List");
			grpSelectProd.appendChild(caption);
			grpSelectProd.setVisible(true);
			grpSelectProd.setStyle("height:46%;overflow:auto;position:absolute;width:99%;top:38%;");
			form.appendChild(grpSelectProd);
			
			grpTotal.setStyle("height:8%;overflow:auto;position:absolute;width:99%;top:84%;");
			form.appendChild(grpTotal);

			confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
			form.appendChild(confirmPanel);
			form.setBorder("normal");
		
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
		
		String validationcode=" C_BPartner.isActive='Y' and C_BPartner.isEmployee='Y' ";
		MLookup bpLookUp = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2893,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 0,
				false, validationcode);
		BPartnerSearchField= new WTableDirEditor("C_BPartner_ID", true, false, true,bpLookUp);
		BPartnerSearchField.addValueChangeListener(this);
		
		
		String cvalidationcode=" C_Charge.isActive='Y' ";
		MLookup chargeLookUp = MLookupFactory.get(Env.getCtx(), m_WindowNo, 3333,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_Charge_ID", 0,
				false, cvalidationcode);
		chargeSearchField= new WTableDirEditor("C_Charge_ID", true, false, true,chargeLookUp);
		chargeSearchField.addValueChangeListener(this);
		
		//Vehicle
		int AD_Column_ID = getAD_Column_ID("C_Invoice","Vehicle_Info_ID");
		int AD_Reference_ID = getAD_Reference_ID("C_Invoice","Vehicle_Info_ID");
		String ValidationCodeVcl  = " Vehicle_Info.isActive = 'Y' ";
		MLookup lookupVcl = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.TableDir, 
				Env.getLanguage(Env.getCtx()), "Vehicle_Info_ID", AD_Reference_ID, false, ValidationCodeVcl);
		vehicleSearch= new WTableDirEditor("Vehicle_Info_ID", true, false, true, lookupVcl);
		vehicleSearch.addValueChangeListener(this);
		
		//Asset
		AD_Column_ID = getAD_Column_ID("C_Invoice","A_Asset_ID");
		String ValidationCodeAst = " A_Asset.isActive = 'Y' ";
		MLookup lookupAst = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.TableDir, 
				Env.getLanguage(Env.getCtx()), "A_Asset_ID", AD_Reference_ID, false, ValidationCodeAst);
		assetSearch = new WTableDirEditor("A_Asset_ID", true, false, true, lookupAst);
		assetSearch.addValueChangeListener(this);		
		
		AD_User_ID=Env.getAD_User_ID(Env.getCtx());
	}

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
		
		row1.appendCellChild(orgLabel,1);
		orgLabel.setStyle("font-weight:bold");
		//row1.appendChild(orgField.getComponent());
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		MOrg org=new MOrg(Env.getCtx(),AD_Org_ID,null);
		orgFieldLabel.setValue(org.getName());
		row1.appendCellChild(orgFieldLabel,2);
		
		//row1.appendCellChild(docTypeLabel,1);
		docTypeLabel.setStyle("font-weight:bold");
        //row1.appendCellChild(docTypeField,2);
		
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
		isProvisionfield.setSelected(true);
		row1.appendCellChild(isProvisionfield,1);
		
		/*bpgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(bpgLabel,1);
		bpgField.setRows(1);
		bpgField.setMold("select");
		KeyNamePair[] bpgFieldKeyNamePair = getBPGroup();

		for (int i = 0; i < bpgFieldKeyNamePair.length; i++)
		{
			bpgField.appendItem(bpgFieldKeyNamePair[i].getName(), bpgFieldKeyNamePair[i]);
		}
		row1.appendCellChild(bpgField,2);
		bpgField.setStyle("width:130px");
		bpgField.addActionListener(this);*/
		
		
		dateInvoicedLabel.setStyle("font-weight: bold");
		row1.appendCellChild(dateInvoicedLabel,1);
		row1.appendCellChild(dateInvoicedField.getComponent(),2);	
				
		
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
		paydocTypeField.setWidth("200px");
		//row1.appendCellChild(paydocTypeField,3);

		
		datePayLabel.setStyle("font-weight: bold");
		row1.appendCellChild(datePayLabel,1);
		row1.appendCellChild(datePayField.getComponent(),2);
		
		row1.appendCellChild(locationLabel,1);
		locationLabel.setStyle("font-weight:bold");
		locationField.setRows(1);
		locationField.setMold("select");
		locationField.setName("type");
		KeyNamePair[] locationKeyNamePair = getLocation();
		locationField.setRows(1);
		locationField.setMold("select");
		//locationField.setWidth("98%");
		ZKUpdateUtil.setWidth(locationField, "100%");
		for (int i = 0; i < locationKeyNamePair.length; i++)
		{
			locationField.appendItem(locationKeyNamePair[i].getName(), locationKeyNamePair[i]);
		}
		locationField.setEnabled(true);
		locationField.addActionListener(this);
		row1.appendCellChild(locationField,2);
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#F0F8FF");		
						
		instrumentField.setRows(1);
		instrumentField.setMold("select");
		instrumentField.setName("Instrument type");				
		KeyNamePair[] refNamePair = getRef();
		
		for (int i = 0; i < refNamePair.length; i++)
		{
			instrumentField.appendItem(refNamePair[i].getName(), refNamePair[i]);
		}						
		instrumentLabel.setStyle("font-weight:bold");
		row1.appendCellChild(instrumentLabel,1);
		row1.appendCellChild(instrumentField,2);
		instrumentField.setWidth("98%");
		instrumentField.addActionListener(this);
		instrumentField.addEventListener(Events.ON_SELECT, this);
		
		row1.appendCellChild(bankAccLabel,1);
		bankAccLabel.setStyle("font-weight:bold");
		bankAccField.setRows(1);
		bankAccField.setMold("select");
		KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();
		Object bankAccFieldvalue =null;
		for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
		{
			bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);			
		}
		row1.appendCellChild(bankAccField,2);
		bankAccField.addActionListener(this);
		bankAccField.setStyle("width:98%");		
		
		BranchLabel.setStyle("font-weight:bold");
		row1.appendCellChild(BranchLabel,1);
		row1.appendCellChild(BranchNameLabel,1);		
		BranchNameLabel.setValue("");
		
		//
		
		LCRefField.setRows(1);
		LCRefField.setMold("select");
		KeyNamePair[] LCRefFieldKeyNamePair = getLCRef();

		for (int i = 0; i < LCRefFieldKeyNamePair.length; i++) {
			LCRefField.appendItem(LCRefFieldKeyNamePair[i].getName(), LCRefFieldKeyNamePair[i]);
		}
		LCRefField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(LCRefLabel, 1);
		row1.appendCellChild(LCRefField, 2);
		//LCRefField.setEnabled(false);
		ZKUpdateUtil.setWidth(LCRefField, "100%");
		LCRefLabel.setStyle("font-weight: bold");
		
		PIRefField.setRows(1);
		PIRefField.setMold("select");
		KeyNamePair[] PIRefFieldKeyNamePair = getPIRef();

		for (int i = 0; i < PIRefFieldKeyNamePair.length; i++) {
			PIRefField.appendItem(PIRefFieldKeyNamePair[i].getName(), PIRefFieldKeyNamePair[i]);
		}
		PIRefField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(PIRefLabel, 1);
		row1.appendCellChild(PIRefField, 2);
		//PIRefField.setEnabled(false);
		ZKUpdateUtil.setWidth(PIRefField, "100%");
		PIRefLabel.setStyle("font-weight: bold");				
		//
					
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		
		// Added by Prova on 01.01.25
		row1.appendCellChild(assetLabel,1);
		assetLabel.setStyle("font-weight: bold");
		row1.appendCellChild(assetSearch.getComponent(),2);
		ZKUpdateUtil.setHflex(assetSearch.getComponent(), "true");
		
		row1.appendCellChild(vehicleLabel,1);
		vehicleLabel.setStyle("font-weight: bold");
		row1.appendCellChild(vehicleSearch.getComponent(),2);
		ZKUpdateUtil.setHflex(vehicleSearch.getComponent(), "true");
		/////////
		
		
		Label Desc = new Label();
		Desc.setValue("Description");
		Desc.setStyle("font-weight:bold");
		//Desc.setStyle("");
		row1.appendCellChild(Desc,1);
		descriptiont.setMultiline(true);
		row1.appendCellChild(descriptiont,7);
		descriptiont.setStyle("width:100%;height:100%;left:3%");
		
		datePayField.setReadWrite(!isSelectionSelected(isProvisionfield));
		instrumentField.setEnabled(!isSelectionSelected(isProvisionfield));
		bankAccField.setEnabled(!isSelectionSelected(isProvisionfield));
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
		
		/*KeyNamePair[] BPartnerKeyNamePair = getBPartners(""+AD_Org_ID);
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
		}*/
		
		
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
		functionField.setWidth("98%");
		for (int i = 0; i < functionKeyNamePair.length; i++)
		{
			functionField.appendItem(functionKeyNamePair[i].getName(), functionKeyNamePair[i]);
		}
		functionField.setEnabled(true);
		functionField.addActionListener(this);
		prow1.appendCellChild(functionField,2);
						
		prow1.appendCellChild(BPartnerLabel,2);
		BPartnerLabel.setStyle("font-weight:bold");
		prow1.appendCellChild(BPartnerSearchField.getComponent(),3);
		ZKUpdateUtil.setWidth(BPartnerSearchField.getComponent() ,"100%");
		
		/*prow1.appendCellChild(BPartnerField,3);
		BPartnerField.addEventListener(Events.ON_SELECT, this);
		BPartnerField.setWidth("98%");*/
				
		prow1.appendCellChild(advPayLabel,2);
		advPayLabel.setStyle("font-weight:bold");
		advPayField.setRows(1);
		advPayField.setMold("select");
		advPayField.setName("type");
		KeyNamePair[] advPayKeyNamePair = getAdvPaymentList();
		advPayField.setRows(1);
		advPayField.setMold("select");
		advPayField.setWidth("98%");
		
		for (int i = 0; i < advPayKeyNamePair.length; i++)
		{
			advPayField.appendItem(advPayKeyNamePair[i].getName(),advPayKeyNamePair[i]);
		}
		advPayField.setEnabled(true);
		advPayField.addActionListener(this);
		prow1.appendCellChild(advPayField,3);
		
		prow1 = prows.newRow();
		prow1.setStyle("border-width:0.1px;background:#F0F8FF");
				
		chargeLabel.setStyle("font-weight:bold");

		prow1.appendCellChild(chargeLabel,1);
		prow1.appendCellChild(chargeSearchField.getComponent(),5);
		ZKUpdateUtil.setWidth(chargeSearchField.getComponent(), "100%");
		
		/*chargeField.setRows(1);
		chargeField.setMold("select");
		KeyNamePair[] chargeFieldKeyNamePair = getCharge();
		
		for (int i = 0; i < chargeFieldKeyNamePair.length; i++)
		{
			chargeField.appendItem(chargeFieldKeyNamePair[i].getName(), chargeFieldKeyNamePair[i]);
		}		
		chargeField.addEventListener(Events.ON_SELECT, this);
		prow1.appendCellChild(chargeField,2);
		chargeField.setStyle("width:98%");	*/
				
		prow1.appendCellChild(isCreditLabel,2);
		isCreditLabel.setStyle("font-weight:bold");
		prow1.appendCellChild(isCreditField,3);
		
		prow1.appendCellChild(stpriceLabel,1);
		stpriceLabel.setStyle("font-weight:bold");
		prow1.appendCellChild(stpriceField.getComponent(),4);
		stpriceField.addValueChangeListener(this);
				
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		grpTotal.getChildren().clear();		
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalLabel.setStyle("font-weight: bold;color:blue");
		TotalRow.appendCellChild(TotalLabel.rightAlign(),7);
		TotalRow.appendCellChild(TotalDrField.rightAlign(),2);
		TotalDrField.setStyle("font-weight:bold;color:blue");

		TotalRow.appendCellChild(TotalCrField.rightAlign(),2);
		TotalCrField.setStyle("font-weight:bold;color:blue");

		TotalRow.appendCellChild(new Label(),8);
		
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
        if(C_BP_Group_ID >0) {	        	
        	extq=extq+" and C_BP_Group_ID ="+C_BP_Group_ID+" ";	        	
        }
        
		String sql = ""
			+"SELECT C_BPartner_ID,Name as bpName FROM  C_BPartner  " +
					"WHERE  isActive='Y' and isEmployee='Y' "+extq //and AD_Org_ID="+orgId
					+" ORDER BY bpName";
		////System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_BPartner", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getBPartners
	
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
					+"and docbasetype in ('API','ARI') ORDER BY name";	
					
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getDocType
	
	private KeyNamePair[] getAdvPaymentList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "SELECT 	C_Payment_ID,documentNo||'['||(Select ch.name from C_Charge ch where ch.C_Charge_ID = p.advCharge_ID)||'] ['||\n" + 
				"	coalesce(payAmt,0)-(Select abs(coalesce(sum(amount),0)) from C_AllocationHdr ah,C_AllocationLine al where ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID and ah.docstatus in ('CO','CL') \n" + 
				"	and al.C_Payment_ID=p.C_Payment_ID)||']'\n" + 
				"FROM  	C_Payment p  \n" + 
				"WHERE  	docstatus in ('CO','CL') and isAllocated='N'\n" + 
				"	and isReceipt='N' and isAdvancePayment='Y'\n" + 
				"	and p.C_BPartner_ID="+C_BPartner_ID+"\n" + 
				"	and p.AD_Client_ID="+AD_Client_ID+"\n" + 
				"ORDER BY C_Payment_ID ";
		
			/*+"SELECT C_Payment_ID,documentNo  "
			+ " FROM  C_Payment  " +
					" WHERE  docstatus in ('CO','CL') and isAllocated='N' "
					+ " and isReceipt='N' and isAdvancePayment='Y'"
					+ " and C_BPartner_ID="+C_BPartner_ID
					+ " and AD_Client_ID="+AD_Client_ID
					+" ORDER BY C_Payment_ID";	//and isSoPriceList='N'
		*/
		return DB.getKeyNamePairs(sql, true);
	}
	
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();
		
		if(((String)name).equals("AD_Org_ID"))
		{
			if(value !="")
			{	
				AD_Org_ID=Integer.parseInt((""+value));
			}

		}
		else if(((String)name).equals("C_BPartner_ID"))
		{
			C_BPartner_ID=0;
			BPartnerSearchField.setValue(value);
			
			if(value !=null)
			{
				C_BPartner_ID = ((Integer)value).intValue();	
			}
			
			KeyNamePair[] advPayKeyNamePair = getAdvPaymentList();
			advPayField.removeAllItems();
			advPayment_ID=0;
			
			for (int i = 0; i < advPayKeyNamePair.length; i++)
			{
				advPayField.appendItem(advPayKeyNamePair[i].getName(),advPayKeyNamePair[i]);
			}
			
			if(C_BPartner_ID > 0) {
				if(advPayKeyNamePair.length > 1)
					advPayField.setFocus(true);
				else
					chargeSearchField.getComponent().setFocus(true);
			}
		}
		else if(((String)name).equals("C_Charge_ID"))
		{			
			C_Charge_ID=0;
			stpriceField.setValue(null);
			
			if(value !=null)
			{
				C_Charge_ID = ((Integer)value).intValue();	
			}
			
			if(C_Charge_ID > 0)
				stpriceField.getComponent().setFocus(true);
		}
		else if (name.equals("priceField"))
		{
			//stpriceField.setValue(value);
			if(value !=null)
			{
				BigDecimal stprice = (BigDecimal)stpriceField.getValue(); //11-11-2020

				if(C_BPartner_ID == 0 && C_Charge_ID == 0) {
					//stpriceField.setValue(null);
					return;
				}
				
				if(C_BPartner_ID <=0) {
					//stpriceField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Please Select Business Partner .");
					return;
				}
				
				if(C_Charge_ID <=0) {
					//stpriceField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Please Select Charge.");
					return;
				}
				
				if(Segment_ID <=0) {
					//stpriceField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Please Select Segment.");
					return;
				}
				
				if(function_ID <=0) {
					//stpriceField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Please Select Function .");
					return;
				}

				if(stprice.compareTo(Env.ZERO) <= 0){
					FDialog.error(m_WindowNo, form, "Error", "Value must be greater than ZERO.");
					//stpriceField.setValue(null);
					return;
				}
				
				if(advPayment_ID >0 ) {
					MPayment pay = new MPayment(Env.getCtx(), advPayment_ID, null);
					String payNo=pay.getDocumentNo();
					
					if(isCreditField.isChecked()) {
      					FDialog.error(m_WindowNo, form, "Error", "Only Debit Amount can be allocated with Advance Payment.");
						stpriceField.setValue(null);
      					return;	
					}
					
					if(pay.isAllocated()) {
						FDialog.error(m_WindowNo, form, "Error", "Entered Advance Payment Already Allocated.");
						stpriceField.setValue(null);
						return;	
					}
					
      				BigDecimal pay_unAllocatedAmt=pay.getPayAmt().subtract(getAllocatedPayAmount(advPayment_ID));
      				if(pay_unAllocatedAmt.compareTo(stprice) < 0) {
      					FDialog.error(m_WindowNo, form, "Error", "Total unAllocated Payment Amount can not be less than or equal to Given Allocate Amount."      			
      							+ " </br> Advance Payment : "+pay.getDocumentNo()
								+ " </br> UnAllocated Amount : "+pay_unAllocatedAmt
								+ " </br> Debit Amount : "+stprice
      							);
						//stpriceField.setValue(null);

      					return;	
      				}
      				
				}
				if(m_selectionList != null && m_selectionList.size() > 0){
					for(int i=0;i<m_detailList.size();i++) {
						
						Vector line=(Vector)m_detailList.get(i);
						int bpartner_ID = (Integer)line.get(0);
						int charge_ID = (Integer)line.get(1);
						boolean creditCheck=(Boolean)line.get(2);
						WNumberEditor dAmtField =(WNumberEditor) line.get(3);
						WNumberEditor cAmtField =(WNumberEditor) line.get(4);
						int payment_ID = (Integer)line.get(5);
									
						MBPartner bp=new MBPartner(Env.getCtx(),bpartner_ID,null);
						MCharge ch=new MCharge(Env.getCtx(),charge_ID,null);
						BigDecimal crAmt=Env.ZERO;
						BigDecimal drAmt=Env.ZERO;
						
						String bpName=bp.getValue()+"-"+bp.getName();
						String chName= ""+ch.getName();
						
						if(creditCheck) {
							crAmt=(BigDecimal)cAmtField.getValue();
						}
						else {
							drAmt=(BigDecimal)dAmtField.getValue();							
						}
						
						String payNo="";
						if(payment_ID >0 ) {
							MPayment pay = new MPayment(Env.getCtx(), payment_ID, null);
							payNo=pay.getDocumentNo();
							
							if(creditCheck) {
		      					FDialog.error(m_WindowNo, form, "Error", "Only Debit Amount can be allocated with Advance Payment."
		      							+ " </br> BP : "+bpName
		      							+ " </br> Charge : "+chName
		      							+ " </br> Advance Payment : "+pay.getDocumentNo()
		      							);
								//stpriceField.setValue(null);

		      					return;	
							}
							
							if(pay.isAllocated()) {
								FDialog.error(m_WindowNo, form, "Error", "Entered Advance Payment Already Allocated."
										+ " </br> BP : "+bpName
										+ " </br> Charge : "+chName
										+ " </br> Advance Payment : "+pay.getDocumentNo()
										);
								//stpriceField.setValue(null);

								return;	
							}
							
		      				BigDecimal pay_unAllocatedAmt=pay.getPayAmt().subtract(getAllocatedPayAmount(payment_ID));
		      				if(pay_unAllocatedAmt.compareTo(drAmt) < 0) {
		      					FDialog.error(m_WindowNo, form, "Error", "Total unAllocated Payment Amount can not be less than or equal to Given Allocate Amount."
		      							+ " </br> BP : "+bpName
		      							+ " </br> Advance Payment : "+pay.getDocumentNo()
										+ " </br> UnAllocated Amount : "+pay_unAllocatedAmt
										+ " </br> Debit Amount : "+drAmt
		      							);
								//stpriceField.setValue(null);

		      					return;	
		      				}
		      				
						}
						
						if(bpartner_ID == C_BPartner_ID && charge_ID == C_Charge_ID) {
							boolean isCr=isCreditField.isChecked();
							String dcr="";
							if(isCr)
								dcr="Credit";
							else
								dcr="Debit";
							
							if(creditCheck == isCr && advPayment_ID == payment_ID) {
								FDialog.error(m_WindowNo, form, "Error", "Same BP and Charge Exists With "+dcr+" Amount Found."
										+ " </br> BP : "+bpName
										+ " </br> Charge : "+chName
										+ " </br> Advance Payment : "+payNo);
								
								//stpriceField.setValue(null);
								return;								
							}
						}
						
					}
					//int sl=m_selectionList.size()+1;
					//addDisplay(sl,stprice);
				}
				//else{
					addReqList();
					totalAmt= Env.ZERO;
					addDisplay(1,stprice);
				//}
					
				if(totalDrAmt.compareTo(Env.ZERO) == 0)
					TotalDrField.setValue("0.00");
				else
					TotalDrField.setValue(""+df.format(totalDrAmt.setScale(2, BigDecimal.ROUND_HALF_UP)));

				if(totalCrAmt.compareTo(Env.ZERO) == 0)
					TotalCrField.setValue("0.00");
				else
					TotalCrField.setValue(""+df.format(totalCrAmt.setScale(2, BigDecimal.ROUND_HALF_UP)));

				C_Charge_ID=0;
				avlQtyField.setValue("");
				//stpriceField.setValue(null);
				chargeSearchField.setValue(null);
				
				//C_BPartner_ID = 0;
				//BPartnerField.setValue(null);
				//BPartnerSearchField.setValue(null);
				
				advPayField.setValue(null);
				advPayment_ID=0;
				
				isCreditField.setChecked(false);
				
				//stpriceField.setValue(null);
				BPartnerSearchField.getComponent().setFocus(true);
				
				//Segment_ID=0;
				//activityField1.setValue(null);
				
				//functionField.setValue(null);
				//function_ID=0;
			}
		}
		// Added by prova
		else if(source == vehicleSearch)
		{
			vehicle_info_id = 0;
			if (value != null) {
				vehicle_info_id = Integer.parseInt(value.toString());
			}
		}
		else if(source == assetSearch)
		{
			asset_ID = 0;
			if (value != null) {
				asset_ID = Integer.parseInt(value.toString());
			}
		}
		//
	}
	
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		 
		if (source == advPayField)
		{
			advPayment_ID=0;
			ListItem listitemBPartner = advPayField.getSelectedItem();
			KeyNamePair BPartnerFieldKeyNamePair = null;
			Object BPartnerFieldvalue=null;
			
			if (listitemBPartner != null)
			{
				BPartnerFieldKeyNamePair = (KeyNamePair)listitemBPartner.getValue();
				BPartnerFieldvalue= BPartnerFieldKeyNamePair.getKey();
				advPayment_ID=Integer.valueOf( BPartnerFieldvalue+"").intValue();
			}
			
			if(advPayment_ID > 0)
				chargeSearchField.getComponent().setFocus(true);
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
		else if (source == PIRefField) {

			ListItem listItembankAcc = PIRefField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			piref_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				piref_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
		}
		else if (source == LCRefField) {

			ListItem listItembankAcc = LCRefField.getSelectedItem();
			Object bankAccFieldvalue = null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			LCRef_ID = 0;

			if (listItembankAcc != null) {
				bankAccFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankAccFieldvalue = bankAccFieldvalueKeyNamePair.getKey();
				LCRef_ID = Integer.valueOf(bankAccFieldvalue + "").intValue();
			}
		}
		else if (source == locationField)
		{
			location_ID=0;
			ListItem listitemWareHouse = locationField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				location_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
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
		/*else if (source == chargeField){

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
		}*/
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
		
		/*if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}*/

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
	
		/*m_orderLineList.clear();
		m_reqProdList.clear();
		m_reqUOMList.clear();
		m_reqQtyList.clear();
		m_reqPriceList.clear();
		m_chargeList.clear();
		m_detailList.clear();*/
		
		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Delete");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);

		t=new Label("Employee");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,3);
		
		t=new Label("Charge Name");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,3);
		
		t=new Label("Debit Amount");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Credit Amount");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Advance Payment Document");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,4);
		
		t=new Label("Segment");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Department");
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
	
	private void addDisplay(int sl,BigDecimal stprice)
	{		
		/*productRow =productRows.newRow();

		if(sl%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
		*/
		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);	
		m_selectionList.add(db);
		//productRow.appendCellChild(db,1);
		
		Vector line=new Vector();
		
		/*MBPartner bp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
		Label bpName = new Label(bp.getValue()+"-"+bp.getName());
		productRow.appendCellChild(bpName,3);
		
		MCharge ch=new MCharge(Env.getCtx(),C_Charge_ID,null);
		Label cName = new Label(""+ch.getName());
		productRow.appendCellChild(cName,3);*/
			
		WNumberEditor dAmtField =  new WNumberEditor("dAmtField", false, false, true, DisplayType.Quantity, "");
		dAmtField.setReadWrite(false);
		//productRow.appendCellChild(dAmtField.getComponent(),2);
		dAmtField.setValue(Env.ZERO);
		
		WNumberEditor cAmtField =  new WNumberEditor("dAmtField", false, false, true, DisplayType.Quantity, "");
		cAmtField.setReadWrite(false);
		//productRow.appendCellChild(cAmtField.getComponent(),2);
		cAmtField.setValue(Env.ZERO);

		if(isCreditField.isChecked()) {
			cAmtField.setValue(stprice);
			cAmtField.setReadWrite(true);
			totalCrAmt=totalCrAmt.add(stprice);
		}
		else {
			dAmtField.setValue(stprice);
			dAmtField.setReadWrite(true);
			totalDrAmt=totalDrAmt.add(stprice);

		}
		/*if(advPayment_ID >0 ) {
			MPayment veh = new MPayment(Env.getCtx(), advPayment_ID, null);
			Label vName = new Label(""+veh.getDocumentNo());
			productRow.appendCellChild(vName,2);
		}else {
			Label vName = new Label("");
			productRow.appendCellChild(vName,2);
		}*/
		

		line.add(C_BPartner_ID);
		line.add(C_Charge_ID);
		line.add(isCreditField.isChecked());
		line.add(dAmtField);
		line.add(cAmtField);
		line.add(advPayment_ID);		
		line.add(db);
		line.add(Segment_ID);
		line.add(function_ID);

		m_detailList.add(line);
		
		if (bpMap.containsKey(C_BPartner_ID)){
			ArrayList cmList=(ArrayList)bpMap.get(C_BPartner_ID);
			cmList.add(line);
			bpMap.put(C_BPartner_ID,cmList);
		}
		else{
			ArrayList cmList=new ArrayList();
			cmList.add(line);
			bpMap.put(C_BPartner_ID,cmList);
		}
		
		Iterator iterator = bpMap.keySet().iterator();
		int cnt=0;
		while( iterator. hasNext())
		{
			int key=(Integer)iterator.next();
			cnt=cnt+1;

			ArrayList cmList=(ArrayList)bpMap.get(key);
			
			BigDecimal bpDr=Env.ZERO;
			BigDecimal bpCr=Env.ZERO;
			
			for(int i=0; i<cmList.size();i++) {
				productRow =productRows.newRow();
				
				if((i+1)%2==0)
					productRow.setStyle("border-width:0.1px;background:#F0F8FF");
				else
					productRow.setStyle("border-width:0.1px;background: #F5F5F5");
				
				Vector hline=(Vector)cmList.get(i);
				int bpartner_ID = (Integer)hline.get(0);
				int charge_ID = (Integer)hline.get(1);
				boolean creditCheck=(Boolean)hline.get(2);
				WNumberEditor dAmtField1 =(WNumberEditor) hline.get(3);
				WNumberEditor cAmtField1 =(WNumberEditor) hline.get(4);
				int payment_ID = (Integer)hline.get(5);
				Checkbox hdb=(Checkbox)hline.get(6);
				
				productRow.appendCellChild(hdb,1);

				MBPartner bp=new MBPartner(Env.getCtx(),bpartner_ID,null);
				
				Label bpName = new Label("");
				productRow.appendCellChild(bpName,3);
								
				if(i== 0) {
					bpName.setValue(bp.getValue()+"-"+bp.getName());
				}				

				MCharge ch=new MCharge(Env.getCtx(),charge_ID,null);
				Label cName = new Label(""+ch.getName());
				productRow.appendCellChild(cName,3);
					
				//productRow.appendCellChild(dAmtField1.getComponent(),2);				
				Label t = new Label();
				if(dAmtField1.getValue() != null && ( (BigDecimal) dAmtField1.getValue()).compareTo(Env.ZERO) ==1) {
					t.setValue(""+df.format((BigDecimal) dAmtField1.getValue()));
				}else {
					t.setValue("0.00");
				}
				productRow.appendCellChild(t.rightAlign(),2);
				
				//productRow.appendCellChild(cAmtField1.getComponent(),2);
				t = new Label();
				if(cAmtField1.getValue() != null && ( (BigDecimal) cAmtField1.getValue()).compareTo(Env.ZERO) ==1) {
					t.setValue(""+df.format((BigDecimal) cAmtField1.getValue()));
				}else {
					t.setValue("0.00");
				}
				productRow.appendCellChild(t.rightAlign(),2);								

				if(payment_ID >0 ) {
					MPaymentExt pay = new MPaymentExt(Env.getCtx(), payment_ID, null);
					MCharge advch=new MCharge(Env.getCtx(),pay.getadvCharge_ID(),null);
      				BigDecimal pay_unAllocatedAmt=pay.getPayAmt().subtract(getAllocatedPayAmount(payment_ID));

					Label vName = new Label(""+pay.getDocumentNo()+"["+advch.getName()+"]["+pay_unAllocatedAmt.setScale(2,BigDecimal.ROUND_HALF_UP)+"]");
					productRow.appendCellChild(vName,4);
				}else {
					Label vName = new Label("");
					productRow.appendCellChild(vName,4);
				}
				
				int segment_ID =(Integer)hline.get(7);
				int Function_ID = (Integer)hline.get(8);
				
				if(segment_ID >0) {
					MActivity seg = new MActivity(Env.getCtx(),segment_ID, null);
					 t= new Label(""+seg.getName() );
					productRow.appendCellChild(t,2);
				}else {
					 t= new Label("");
					productRow.appendCellChild(t,2);
				}
								
				if(Function_ID > 0) {
					MElementValue funct =new MElementValue(Env.getCtx(), Function_ID, null);
					 t= new Label(""+funct.getName() );
					productRow.appendCellChild(t,2);			
				}else {
					 t= new Label("");
					productRow.appendCellChild(t,2);
				}
				
				if(dAmtField1.getValue() != null && ( (BigDecimal) dAmtField1.getValue()).compareTo(Env.ZERO) ==1) {
					bpDr=bpDr.add((BigDecimal) dAmtField1.getValue());
				}
				if(cAmtField1.getValue() != null && ( (BigDecimal) cAmtField1.getValue()).compareTo(Env.ZERO) ==1) {
					bpCr=bpCr.add((BigDecimal) cAmtField1.getValue());
				}				
			}
			//----- bp wise total
			productRow =productRows.newRow();
			productRow.setStyle("border-width:0.1px;background: #E6E6FA");
			Label t = new Label("Total"); //new Label("Total");
			t.setStyle("font-weight:bold;color:blue");
			productRow.appendCellChild(t.rightAlign(),7);
			
			t = new Label();
			if(bpDr ==null || bpDr.compareTo(Env.ZERO) == 0 )
				t.setValue("0.00");
			else
				t.setValue(""+df.format(bpDr));
			t.setStyle("font-weight:bold;color:blue");
			productRow.appendCellChild(t.rightAlign(),2);
			
			t = new Label();
			if(bpCr ==null || bpCr.compareTo(Env.ZERO) == 0)
				t.setValue("0.00");
			else
				t.setValue(""+df.format(bpCr));
			t.setStyle("font-weight:bold;color:blue");
			productRow.appendCellChild(t.rightAlign(),2);
			
			t = new Label();
			productRow.appendCellChild(t.rightAlign(),8);
			//====================
		}
		
	}
	
	
	private void addDisplayAfterDelete()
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
		
		grpSelectProd.getChildren().clear();

		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Delete");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);

		t=new Label("Employee");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,3);
		
		t=new Label("Charge Name");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,3);
		
		t=new Label("Debit Amount");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Credit Amount");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Advance Payment Document");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,4);
		
		t=new Label("Segment");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Department");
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
		
		Iterator iterator = bpMap.keySet().iterator();
		int cnt=0;
		while( iterator. hasNext())
		{
			int key=(Integer)iterator.next();
			cnt=cnt+1;

			BigDecimal bpDr=Env.ZERO;
			BigDecimal bpCr=Env.ZERO;
			
			ArrayList cmList=(ArrayList)bpMap.get(key);
			
			for(int i=0; i<cmList.size();i++) {
				productRow =productRows.newRow();
				
				if((i+1)%2==0)
					productRow.setStyle("border-width:0.1px;background:#F0F8FF");
				else
					productRow.setStyle("border-width:0.1px;background: #F5F5F5");
				
				Vector hline=(Vector)cmList.get(i);
				int bpartner_ID = (Integer)hline.get(0);
				int charge_ID = (Integer)hline.get(1);
				boolean creditCheck=(Boolean)hline.get(2);
				WNumberEditor dAmtField1 =(WNumberEditor) hline.get(3);
				WNumberEditor cAmtField1 =(WNumberEditor) hline.get(4);
				int payment_ID = (Integer)hline.get(5);
				Checkbox hdb=(Checkbox)hline.get(6);
				
				productRow.appendCellChild(hdb,1);

				MBPartner bp=new MBPartner(Env.getCtx(),bpartner_ID,null);
				
				Label bpName = new Label("");
				productRow.appendCellChild(bpName,3);

				if(i== 0) {
					bpName.setValue(bp.getValue()+"-"+bp.getName());
				}
				
				MCharge ch=new MCharge(Env.getCtx(),charge_ID,null);
				Label cName = new Label(""+ch.getName());
				productRow.appendCellChild(cName,3);
					
				//productRow.appendCellChild(dAmtField1.getComponent(),2);
				//productRow.appendCellChild(cAmtField1.getComponent(),2);
				t = new Label();
				if(dAmtField1.getValue() != null && ( (BigDecimal) dAmtField1.getValue()).compareTo(Env.ZERO) ==1) {
					t.setValue(""+df.format((BigDecimal) dAmtField1.getValue()));
				}else {
					t.setValue("0.00");
				}
				productRow.appendCellChild(t.rightAlign(),2);
				
				t = new Label();
				if(cAmtField1.getValue() != null && ( (BigDecimal) cAmtField1.getValue()).compareTo(Env.ZERO) ==1) {
					t.setValue(""+df.format((BigDecimal) cAmtField1.getValue()));
				}else {
					t.setValue("0.00");
				}
				productRow.appendCellChild(t.rightAlign(),2);
				

				if(payment_ID >0 ) {
					MPaymentExt pay = new MPaymentExt(Env.getCtx(), payment_ID, null);
					MCharge advch=new MCharge(Env.getCtx(),pay.getadvCharge_ID(),null);
      				BigDecimal pay_unAllocatedAmt=pay.getPayAmt().subtract(getAllocatedPayAmount(payment_ID));

					Label vName = new Label(""+pay.getDocumentNo()+"["+advch.getName()+"]["+pay_unAllocatedAmt.setScale(2,BigDecimal.ROUND_HALF_UP)+"]");
					productRow.appendCellChild(vName,4);
				}else {
					Label vName = new Label("");
					productRow.appendCellChild(vName,4);
				}
				
				int segment_ID =(Integer)hline.get(7);
				int Function_ID = (Integer)hline.get(8);
				
				if(segment_ID >0) {
					MActivity seg = new MActivity(Env.getCtx(),segment_ID, null);
					 t= new Label(""+seg.getName() );
					productRow.appendCellChild(t,2);
				}else {
					 t= new Label("");
					productRow.appendCellChild(t,2);
				}
								
				if(Function_ID > 0) {
					MElementValue funct =new MElementValue(Env.getCtx(), Function_ID, null);
					 t= new Label(""+funct.getName() );
					productRow.appendCellChild(t,2);			
				}else {
					 t= new Label("");
					productRow.appendCellChild(t,2);
				}
				
				if(dAmtField1.getValue() != null && ( (BigDecimal) dAmtField1.getValue()).compareTo(Env.ZERO) ==1) {
					totalDrAmt=totalDrAmt.add((BigDecimal) dAmtField1.getValue());
					bpDr=bpDr.add((BigDecimal) dAmtField1.getValue());
				}
				if(cAmtField1.getValue() != null && ( (BigDecimal) cAmtField1.getValue()).compareTo(Env.ZERO) ==1) {
					totalCrAmt=totalCrAmt.add((BigDecimal) cAmtField1.getValue());
					bpCr=bpCr.add((BigDecimal) cAmtField1.getValue());
				}
			}
			
			//----- bp wise total
			productRow =productRows.newRow();
			productRow.setStyle("border-width:0.1px;background: #E6E6FA");
			t = new Label("Total"); //new Label("Total");
			t.setStyle("font-weight:bold;color:blue");
			productRow.appendCellChild(t.rightAlign(),7);
			
			t = new Label();
			if(bpDr ==null || bpDr.compareTo(Env.ZERO) == 0 )
				t.setValue("0.00");
			else
				t.setValue(""+df.format(bpDr));
			t.setStyle("font-weight:bold;color:blue");
			productRow.appendCellChild(t.rightAlign(),2);
			
			t = new Label();
			if(bpCr ==null || bpCr.compareTo(Env.ZERO) == 0)
				t.setValue("0.00");
			else
				t.setValue(""+df.format(bpCr));
			t.setStyle("font-weight:bold;color:blue");
			productRow.appendCellChild(t.rightAlign(),2);
			
			t = new Label();
			productRow.appendCellChild(t.rightAlign(),8);
		}
		
		/*for(int i=0;i<m_detailList.size();i++) {
			Vector line=(Vector)m_detailList.get(i);
			int bpartner_ID = (Integer)line.get(0);
			int charge_ID = (Integer)line.get(1);
			boolean creditCheck=(Boolean)line.get(2);
			WNumberEditor dAmtField =(WNumberEditor) line.get(3);
			WNumberEditor cAmtField =(WNumberEditor) line.get(4);
			int payment_ID = (Integer)line.get(5);
			
			Checkbox db=(Checkbox)m_selectionList.get(i);
			
			int sl = (i+1);
			productRow =productRows.newRow();

			if(sl%2==0)
				productRow.setStyle("border-width:0.1px;background:#F0F8FF");
			else
				productRow.setStyle("border-width:0.1px;background: #F5F5F5");
			

			productRow.appendCellChild(db,1);
			
			MBPartner bp=new MBPartner(Env.getCtx(),bpartner_ID,null);
			Label bpName = new Label(bp.getValue()+"-"+bp.getName());
			productRow.appendCellChild(bpName,3);
			
			MCharge ch=new MCharge(Env.getCtx(),charge_ID,null);
			Label cName = new Label(""+ch.getName());
			productRow.appendCellChild(cName,3);
				
			productRow.appendCellChild(dAmtField.getComponent(),2);			
			productRow.appendCellChild(cAmtField.getComponent(),2);

			if(creditCheck) {
				BigDecimal crAmt=(BigDecimal)cAmtField.getValue();
				totalCrAmt=totalCrAmt.add(crAmt);
			}
			else {
				BigDecimal drAmt=(BigDecimal)dAmtField.getValue();
				totalDrAmt=totalDrAmt.add(drAmt);
			}
			if(payment_ID >0 ) {
				MPayment veh = new MPayment(Env.getCtx(), payment_ID, null);
				Label vName = new Label(""+veh.getDocumentNo());
				productRow.appendCellChild(vName,2);
			}else {
				Label vName = new Label("");
				productRow.appendCellChild(vName,2);
			}
		}*/
		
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
		
		m_priceList_ID= getSalesPricelistID("Purchase");

		if(m_priceList_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Purchase PriceList Not Found.");
			return;
		}
		c_doctype_id = getDocType_ID("AP Invoice");
		if(c_doctype_id <= 0){
			FDialog.error(m_WindowNo, form, "Error", "AP Invoice Doctype not found.");
			return;
		}
		
		if(dateInvoicedField.getValue() == null){
			FDialog.error(m_WindowNo, form, "Error", "Please Enter Invoice Date.");
			return;
		}
		
		if(location_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error", "Please Select Location.");
			return;
		}
		
		if(m_detailList != null && m_detailList.size() > 0){
			
		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "No Data found To Save.");
			return;
		}
		
		int C_Tax_ID=getTaxLists(AD_Org_ID);
		
		if(C_Tax_ID <= 0){
			//FDialog.error(m_WindowNo, form, "Error", "No Tax Found. ");
			//return;
		}
		
		pay_c_doctype_id = getDocType_ID("AP Payment");		
		if(pay_c_doctype_id <=0   && !isSelectionSelected(isProvisionfield) ) {
			FDialog.error(m_WindowNo, form, "Error", "Select Payment Document.");
			return;			
		}
	
		MDocType pdoc=new MDocType(Env.getCtx(),pay_c_doctype_id,null);
		MDocType doc=new MDocType(Env.getCtx(),c_doctype_id,null);
		
		if( pay_c_doctype_id > 0 && pdoc.getDocBaseType().equals("APP") && doc.getDocBaseType().equals("ARI") ){
			FDialog.error(m_WindowNo, "Sales Invoice not allowed in AP Payment.");
			return;
		}
		if(pay_c_doctype_id > 0 && pdoc.getDocBaseType().equals("ARR") && doc.getDocBaseType().equals("API") ){
			FDialog.error(m_WindowNo, "Sales Invoice not allowed in AP Payment.");
			return;
		}
		
		if(datePayField.getValue() == null && !isSelectionSelected(isProvisionfield) ){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Payment Date.");
			return;
		}
		
		if(ad_ref_List_ID<=0  && !isSelectionSelected(isProvisionfield) ) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Instr Type.");
			return;
		}
		if(C_Bank_Account_ID<=0  && !isSelectionSelected(isProvisionfield) ) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Bank.");
			return;
		}
		//}
		
		String req_ids="";
		String givenMovementList_msg="<b><font size=1>Confirm Invoice.</font></b>";
		givenMovementList_msg=givenMovementList_msg+"<br>" +
				"<table border='1'>" +
					"<tr>" +
				    "<td BGCOLOR='#C0C0C0'><font size=1>Employee</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>Charge</font></td>"+
						"<td BGCOLOR='#C0C0C0'><font size=1>Debit Amount</font></td>" +
						"<td BGCOLOR='#C0C0C0'><font size=1>Credit Amount</font></td>" +
						"<td BGCOLOR='#C0C0C0'><font size=1>Advance Payment</font></td>" +

						"</tr>";
		
		BigDecimal totalAmt=Env.ZERO;
		BigDecimal totalDrAmt=Env.ZERO;
		BigDecimal totalCrAmt=Env.ZERO;

		/*HashMap saveMap=new HashMap();
		
		for(int i=0;i<m_detailList.size();i++) {
			
			Vector line=(Vector)m_detailList.get(i);
			int bpartner_ID = (Integer)line.get(0);
			int charge_ID = (Integer)line.get(1);
			boolean creditCheck=(Boolean)line.get(2);
			WNumberEditor dAmtField =(WNumberEditor) line.get(3);
			WNumberEditor cAmtField =(WNumberEditor) line.get(4);
			int payment_ID = (Integer)line.get(5);
						
			MBPartner bp=new MBPartner(Env.getCtx(),bpartner_ID,null);
			MCharge ch=new MCharge(Env.getCtx(),charge_ID,null);
			BigDecimal crAmt=Env.ZERO;
			BigDecimal drAmt=Env.ZERO;
			
			String bpName=bp.getValue()+"-"+bp.getName();
			String chName= ""+ch.getName();
			
			if(creditCheck) {
				crAmt=(BigDecimal)cAmtField.getValue();
				totalCrAmt=totalCrAmt.add(crAmt);
				if(crAmt.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Credit Amount must be greater than ZERO."
							+ " </br> BP : "+bpName
							+ " </br> Charge : "+chName);
					return;				
				}
			}
			else {
				drAmt=(BigDecimal)dAmtField.getValue();
				totalDrAmt=totalDrAmt.add(drAmt);
				if(drAmt.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Debit Amount must be greater than ZERO."
							+ " </br> BP : "+bpName
							+ " </br> Charge : "+chName);
					return;				
				}
			}
			String payNo="";
			if(payment_ID >0 ) {
				MPayment pay = new MPayment(Env.getCtx(), payment_ID, null);
				payNo=pay.getDocumentNo();
				
				if(pay.isAllocated()) {
					FDialog.error(m_WindowNo, form, "Error", "Entered Advance Payment Already Allocated."
							+ " </br> BP : "+bpName
							+ " </br> Charge : "+chName);
					return;	
				}
			}
			
			int key=bpartner_ID;
			
			if(saveMap.containsKey(key))
			{
				ArrayList invlist=(ArrayList)saveMap.get(key);
				invlist.add(line);
				saveMap.put(key,invlist);
			}else{
				ArrayList invlist=new ArrayList();
				invlist.add(line);
				saveMap.put(key,invlist);
			}			
		}*/

		isSCANeeded =false;
		bpMapSCA.clear();
		
		Iterator iterator = bpMap.keySet().iterator(); 
		while( iterator. hasNext() )
		{
			int C_BPartner_ID=(Integer)iterator.next();
			ArrayList invlist=(ArrayList)bpMap.get(C_BPartner_ID);
			MBPartner bp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
			String bpName=bp.getValue()+"-"+bp.getName();

			//
			boolean locFound = false;
			MBPartnerLocation[] locs = bp.getLocations(false);
			if (locs != null)
			{
				for (int i = 0; i < locs.length; i++)
				{
					locFound = true;
				}			 
			}			
			if(!locFound) {
				FDialog.error(m_WindowNo, form, "Error", "BPartner No Address "
						+ " </br> BP : "+bpName );
				return;	
			}
			//
			
			
  			HashMap advPayList=new HashMap();
  			Boolean isPayCreated=false;
  			BigDecimal payAmt=Env.ZERO;
  			BigDecimal total_payAmt=Env.ZERO;

			for(int i=0;i<invlist.size();i++) {
				Vector line=(Vector)invlist.get(i);
				int bpartner_ID = (Integer)line.get(0);
				int charge_ID = (Integer)line.get(1);
				boolean creditCheck=(Boolean)line.get(2);
				WNumberEditor dAmtField =(WNumberEditor) line.get(3);
				WNumberEditor cAmtField =(WNumberEditor) line.get(4);
				int payment_ID = (Integer)line.get(5);
				MCharge ch=new MCharge(Env.getCtx(),charge_ID,null);
				
				BigDecimal crAmt=Env.ZERO;
				BigDecimal drAmt=Env.ZERO;
				
				String chName= ""+ch.getName();
				
				if(creditCheck) {
					crAmt=(BigDecimal)cAmtField.getValue();
					totalCrAmt=totalCrAmt.add(crAmt);
					if(crAmt.compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Credit Amount must be greater than ZERO."
								+ " </br> BP : "+bpName
								+ " </br> Charge : "+chName);
						return;				
					}
				}
				else {
					drAmt=(BigDecimal)dAmtField.getValue();
					totalDrAmt=totalDrAmt.add(drAmt);
					if(drAmt.compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Debit Amount must be greater than ZERO."
								+ " </br> BP : "+bpName
								+ " </br> Charge : "+chName);
						return;				
					}
				}
				String payNo="";
				if(payment_ID >0 ) {
					MPayment pay = new MPayment(Env.getCtx(), payment_ID, null);
					payNo=pay.getDocumentNo();
					
					if(pay.isAllocated()) {
						FDialog.error(m_WindowNo, form, "Error", "Entered Advance Payment Already Allocated."
								+ " </br> BP : "+bpName
								+ " </br> Charge : "+chName);
						return;	
					}
				}
				
				BigDecimal invAmt=Env.ZERO;
				
				if(creditCheck)
					invAmt=((BigDecimal)cAmtField.getValue()).negate();
				else
					invAmt=(BigDecimal)dAmtField.getValue();
				
				if(payment_ID > 0) {
					/*Vector advLine=new Vector();
					advLine.add(payment_ID);
					advLine.add(invAmt);
					advPayList.add(advLine);*/
					
					if(advPayList.containsKey(payment_ID))
					{
						BigDecimal prev_invAmt=(BigDecimal)advPayList.get(payment_ID);
						BigDecimal newInvAmt=prev_invAmt.add(invAmt);
						advPayList.put(payment_ID,newInvAmt);
					}else{
						advPayList.put(payment_ID,invAmt);
					}	
				}
				else {
					payAmt=payAmt.add(invAmt);
				}
				
				if(payment_ID <= 0 && invAmt.compareTo(Env.ZERO) > 0)
				{
					isPayCreated=true;
				}
				
				total_payAmt=total_payAmt.add(invAmt);
				
				String bpn="";
				
				if(i==0) {
					bpn=bpName;	
				}
				else {
					bpn="";
				}
				
				givenMovementList_msg=givenMovementList_msg+"" +
						"<tr>" +
						"<td><font size=-2>"+bpn+"</font></td>" +
						"<td><font size=-2>"+ch.getName()+"</font></td>" +
						"<td><font size=-2>"+drAmt+"</font></td>" +
						"<td><font size=-2>"+crAmt+"</font></td>" +
						"<td><font size=-2>"+payNo+"</font></td>" +
					    "</tr>";	
			}
			
			//if(total_payAmt.compareTo(Env.ZERO) <= 0) {
			if(total_payAmt.compareTo(Env.ZERO) == 0) {
				//FDialog.error(m_WindowNo, form, "Error", "Total Amount can not be less than or equal to ZERO."
				//FDialog.error(m_WindowNo, form, "Error", "Total Amount can not be equal to ZERO."
				//		+ " </br> BP : "+bpName);
				//return;					
			}
			
			if(total_payAmt.compareTo(Env.ZERO) < 0) {
				isSCANeeded=true;
				bpMapSCA.put(C_BPartner_ID, total_payAmt);				
			}
			
			BigDecimal totalallocatedAmt=Env.ZERO;
			BigDecimal inv_unAllocatedAmt=total_payAmt.subtract(payAmt);
			Iterator advIterator = advPayList.keySet().iterator(); 
			while( advIterator. hasNext() )
			{
				int pay_ID=(Integer)advIterator.next();
  				BigDecimal allocateAmt=(BigDecimal)advPayList.get(pay_ID);
  				
  				MPayment pay=new MPayment(Env.getCtx(),pay_ID,null);
  				
  				BigDecimal invEligibleAmt=inv_unAllocatedAmt.subtract(totalallocatedAmt);
  				BigDecimal pay_unAllocatedAmt=pay.getPayAmt().subtract(getAllocatedPayAmount(pay_ID));

  				if(pay_unAllocatedAmt.compareTo(allocateAmt) < 0) {
  					FDialog.error(m_WindowNo, form, "Error", "Total unAllocated Payment Amount can not be less than Given Allocate Amount."
  							+ " </br> BP : "+bpName
  							+ " </br> Advance Payment : "+pay.getDocumentNo()
  							+ " </br> UnAllocated Amount : "+pay_unAllocatedAmt
  							+ " </br> Given Payment : "+invEligibleAmt
  							);
  					return;	
  				}
  				
  				totalallocatedAmt=totalallocatedAmt.add(allocateAmt);	

			}
			/*if( advPayList.size() > 0 ) {
  				for(int j=0; j<advPayList.size();j++) {
      				Vector advLine=(Vector)advPayList.get(j);
      				int payID=(Integer)advLine.get(0);
      				BigDecimal allocateAmt=(BigDecimal)advLine.get(1);
      				MPayment pay=new MPayment(Env.getCtx(),payID,null);
      				
      				BigDecimal invEligibleAmt=inv_unAllocatedAmt.subtract(totalallocatedAmt);
      				BigDecimal pay_unAllocatedAmt=pay.getPayAmt().subtract(getAllocatedPayAmount(payID));

      				if(pay_unAllocatedAmt.compareTo(allocateAmt) < 0) {
      					FDialog.error(m_WindowNo, form, "Error", "Total unAllocated Payment Amount can not be less than Given Allocate Amount."
      							+ " </br> BP : "+bpName
      							+ " </br> Advance Payment : "+pay.getDocumentNo()
      							+ " </br> UnAllocated Amount : "+pay_unAllocatedAmt
      							+ " </br> Given Payment : "+invEligibleAmt
      							);
      					return;	
      				}
      				
      				totalallocatedAmt=totalallocatedAmt.add(allocateAmt);	
  				}
  				*/
  				
  				if(totalallocatedAmt.compareTo(inv_unAllocatedAmt) > 0) {
  					FDialog.error(m_WindowNo, form, "Error", "Total Allocated Amount can not be greater than total Payment Amount."
  							+ " </br> BP : "+bpName);
  					return;	
  				}
  				
			//}

		}
		
		givenMovementList_msg=givenMovementList_msg+"" +
				"<tr>" +
				"<td><font size=-2></font></td>" +
				"<td><font size=-2>Total</font></td>" +
				"<td><font size=-2>"+totalDrAmt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
				"<td><font size=-2>"+totalCrAmt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
				"<td><font size=-2></font></td>" +
				"</tr>";	
		givenMovementList_msg=givenMovementList_msg+"</table>";
		givenMovementList_msg=givenMovementList_msg+"<table>";
		
		
		if(isSCANeeded) {
			
			dr_charge_ID= getchargeSCA("Salary Clearing Account");
			
			if(dr_charge_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "'Salary Clearing Account' charge not found. " );
				return;
			}
		}
		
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

	private int getchargeSCA(String name) {
		int charge_ID =0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_Charge_ID "
					+ "	from C_Charge"
					+ " where isactive ='Y' and name = '"+name+"' "
					+ " and AD_Client_ID = "+AD_Client_ID
					+ "";

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	charge_ID= rs.getInt(1);
            }
        } // try
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
		return charge_ID;
	}

	private void cmd_save() {
		// TODO Auto-generated method stub
		
		//Boolean IsCommit = true;
		info="";
		

		if(AD_Org_ID <= 0){
			
			FDialog.error(m_WindowNo, form, "Error", "Please Select Organization.");
			return;
		}
		
		m_priceList_ID= getSalesPricelistID("Purchase");

		if(m_priceList_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Purchase PriceList Not Found.");
			return;
		}
		c_doctype_id = getDocType_ID("AP Invoice");
		if(c_doctype_id <= 0){
			FDialog.error(m_WindowNo, form, "Error", "AP Invoice Doctype not found.");
			return;
		}
		
		if(dateInvoicedField.getValue() == null){
			FDialog.error(m_WindowNo, form, "Error", "Please Enter Invoice Date.");
			return;
		}
		
		if(m_detailList != null && m_detailList.size() > 0){
			
		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "No Data found To Save.");
			return;
		}
		
		int C_Tax_ID=getTaxLists(AD_Org_ID);
		
		if(C_Tax_ID <= 0){
			//FDialog.error(m_WindowNo, form, "Error", "No Tax Found. ");
			//return;
		}
		
		pay_c_doctype_id = getDocType_ID("AP Payment");		
		if(pay_c_doctype_id <=0   && !isSelectionSelected(isProvisionfield) ) {
			FDialog.error(m_WindowNo, form, "Error", "Select Payment Document.");
			return;			
		}
	
		MDocType pdoc=new MDocType(Env.getCtx(),pay_c_doctype_id,null);
		MDocType doc=new MDocType(Env.getCtx(),c_doctype_id,null);
		
		if( pay_c_doctype_id > 0 && pdoc.getDocBaseType().equals("APP") && doc.getDocBaseType().equals("ARI") ){
			FDialog.error(m_WindowNo, "Sales Invoice not allowed in AP Payment.");
			return;
		}
		if(pay_c_doctype_id > 0 && pdoc.getDocBaseType().equals("ARR") && doc.getDocBaseType().equals("API") ){
			FDialog.error(m_WindowNo, "Sales Invoice not allowed in AP Payment.");
			return;
		}
		
		if(datePayField.getValue() == null && !isSelectionSelected(isProvisionfield) ){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Payment Date.");
			return;
		}
		
		if(ad_ref_List_ID<=0  && !isSelectionSelected(isProvisionfield) ) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Instr Type.");
			return;
		}
		if(C_Bank_Account_ID<=0  && !isSelectionSelected(isProvisionfield) ) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Bank.");
			return;
		}
		
		BigDecimal totalAmt=Env.ZERO;
		BigDecimal totalDrAmt=Env.ZERO;
		BigDecimal totalCrAmt=Env.ZERO;

		Iterator iterator1 = bpMap.keySet().iterator(); 
		while( iterator1. hasNext() )
		{
			int C_BPartner_ID=(Integer)iterator1.next();
			ArrayList invlist=(ArrayList)bpMap.get(C_BPartner_ID);
			MBPartner bp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
			String bpName=bp.getValue()+"-"+bp.getName();

  			HashMap advPayList=new HashMap();
  			Boolean isPayCreated=false;
  			BigDecimal payAmt=Env.ZERO;
  			BigDecimal total_payAmt=Env.ZERO;

			for(int i=0;i<invlist.size();i++) {
				Vector line=(Vector)invlist.get(i);
				int bpartner_ID = (Integer)line.get(0);
				int charge_ID = (Integer)line.get(1);
				boolean creditCheck=(Boolean)line.get(2);
				WNumberEditor dAmtField =(WNumberEditor) line.get(3);
				WNumberEditor cAmtField =(WNumberEditor) line.get(4);
				int payment_ID = (Integer)line.get(5);
				MCharge ch=new MCharge(Env.getCtx(),charge_ID,null);
				
				BigDecimal crAmt=Env.ZERO;
				BigDecimal drAmt=Env.ZERO;
				
				String chName= ""+ch.getName();
				
				if(creditCheck) {
					crAmt=(BigDecimal)cAmtField.getValue();
					totalCrAmt=totalCrAmt.add(crAmt);
					if(crAmt.compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Credit Amount must be greater than ZERO."
								+ " </br> BP : "+bpName
								+ " </br> Charge : "+chName);
						return;				
					}
				}
				else {
					drAmt=(BigDecimal)dAmtField.getValue();
					totalDrAmt=totalDrAmt.add(drAmt);
					if(drAmt.compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Debit Amount must be greater than ZERO."
								+ " </br> BP : "+bpName
								+ " </br> Charge : "+chName);
						return;				
					}
				}
				String payNo="";
				if(payment_ID >0 ) {
					MPayment pay = new MPayment(Env.getCtx(), payment_ID, null);
					payNo=pay.getDocumentNo();
					
					if(pay.isAllocated()) {
						FDialog.error(m_WindowNo, form, "Error", "Entered Advance Payment Already Allocated."
								+ " </br> BP : "+bpName
								+ " </br> Charge : "+chName);
						return;	
					}
				}
				
				BigDecimal invAmt=Env.ZERO;
				
				if(creditCheck)
					invAmt=((BigDecimal)cAmtField.getValue()).negate();
				else
					invAmt=(BigDecimal)dAmtField.getValue();
				
				if(payment_ID > 0) {
					/*Vector advLine=new Vector();
					advLine.add(payment_ID);
					advLine.add(invAmt);
					advPayList.add(advLine);*/
					
					if(advPayList.containsKey(payment_ID))
					{
						BigDecimal prev_invAmt=(BigDecimal)advPayList.get(payment_ID);
						BigDecimal newInvAmt=prev_invAmt.add(invAmt);
						advPayList.put(payment_ID,newInvAmt);
					}else{
						advPayList.put(payment_ID,invAmt);
					}	
				}
				else {
					payAmt=payAmt.add(invAmt);
				}
				
				if(payment_ID <= 0 && invAmt.compareTo(Env.ZERO) > 0)
				{
					isPayCreated=true;
				}
				
				total_payAmt=total_payAmt.add(invAmt);				

			}
			
			/*
			if(total_payAmt.compareTo(Env.ZERO) <= 0) {
				
				FDialog.error(m_WindowNo, form, "Error", "Total Amount can not be less than or equal to ZERO."
						+ " </br> BP : "+bpName);
				return;	
				
			}
			*/
			
			if(total_payAmt.compareTo(Env.ZERO) == 0) {
				//FDialog.error(m_WindowNo, form, "Error", "Total Amount can not be equal to ZERO."
					//	+ " </br> BP : "+bpName);
				//return;					
			}
			
			BigDecimal totalallocatedAmt=Env.ZERO;
			BigDecimal inv_unAllocatedAmt=total_payAmt.subtract(payAmt);
			Iterator advIterator = advPayList.keySet().iterator(); 
			while( advIterator. hasNext() )
			{
				int pay_ID=(Integer)advIterator.next();
  				BigDecimal allocateAmt=(BigDecimal)advPayList.get(pay_ID);
  				
  				MPayment pay=new MPayment(Env.getCtx(),pay_ID,null);
  				
  				BigDecimal invEligibleAmt=inv_unAllocatedAmt.subtract(totalallocatedAmt);
  				BigDecimal pay_unAllocatedAmt=pay.getPayAmt().subtract(getAllocatedPayAmount(pay_ID));

  				if(pay_unAllocatedAmt.compareTo(allocateAmt) < 0) {
  					FDialog.error(m_WindowNo, form, "Error", "Total unAllocated Payment Amount can not be less than Given Allocate Amount."
  							+ " </br> BP : "+bpName
  							+ " </br> Advance Payment : "+pay.getDocumentNo()
  							+ " </br> UnAllocated Amount : "+pay_unAllocatedAmt
  							+ " </br> Given Payment : "+invEligibleAmt
  							);
  					return;	
  				}
  				
  				totalallocatedAmt=totalallocatedAmt.add(allocateAmt);	

			}
			/*if( advPayList.size() > 0 ) {
  				for(int j=0; j<advPayList.size();j++) {
      				Vector advLine=(Vector)advPayList.get(j);
      				int payID=(Integer)advLine.get(0);
      				BigDecimal allocateAmt=(BigDecimal)advLine.get(1);
      				MPayment pay=new MPayment(Env.getCtx(),payID,null);
      				
      				BigDecimal invEligibleAmt=inv_unAllocatedAmt.subtract(totalallocatedAmt);
      				BigDecimal pay_unAllocatedAmt=pay.getPayAmt().subtract(getAllocatedPayAmount(payID));

      				if(pay_unAllocatedAmt.compareTo(allocateAmt) < 0) {
      					FDialog.error(m_WindowNo, form, "Error", "Total unAllocated Payment Amount can not be less than Given Allocate Amount."
      							+ " </br> BP : "+bpName
      							+ " </br> Advance Payment : "+pay.getDocumentNo()
      							+ " </br> UnAllocated Amount : "+pay_unAllocatedAmt
      							+ " </br> Given Payment : "+invEligibleAmt
      							);
      					return;	
      				}
      				
      				totalallocatedAmt=totalallocatedAmt.add(allocateAmt);	
  				}
  				*/
  				
  				if(totalallocatedAmt.compareTo(inv_unAllocatedAmt) > 0) {
  					FDialog.error(m_WindowNo, form, "Error", "Total Allocated Amount can not be greater than total Payment Amount."
  							+ " </br> BP : "+bpName);
  					return;	
  				}
  				
			//}

		}
		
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
		
		String givenMovementList_msg="<br>" +
				"<table border='1'>" +
					"<tr>" +
				    "<td BGCOLOR='#C0C0C0'><font size=1>Employee</font></td>"+
					"<td BGCOLOR='#C0C0C0'><font size=1>Invoice</font></td>"+
					"<td BGCOLOR='#C0C0C0'><font size=1>Payment</font></td>" +
					"</tr>";
		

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
	      		
	      		Iterator iterator = bpMap.keySet().iterator(); 
				while( iterator. hasNext() )
				{
					int C_BPartner_ID=(Integer)iterator.next();
					ArrayList invlist=(ArrayList)bpMap.get(C_BPartner_ID);
					MBPartner bp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
					
					if(invlist == null || invlist.size() <= 0)
						continue;
					
					givenMovementList_msg=givenMovementList_msg+
							"<tr>" +
						    "<td ><font size=1>"+bp.getValue()+"-"+bp.getName()+"</font></td>"
							;

					MInvoiceExt inv=new MInvoiceExt(Env.getCtx(), 0, get_TrxName());	      			
	      			inv.setAD_Org_ID(AD_Org_ID);	
	      			inv.setIsSOTrx(IsSOTrx); 
	      			inv.setC_BPartner_ID(C_BPartner_ID);
	      			inv.setDocStatus(inv.DOCSTATUS_Drafted);
	      			inv.setDocAction(inv.DOCACTION_Complete);
	      			inv.setM_PriceList_ID(m_priceList_ID);
	      			inv.setDateAcct(DateInv);
	      			inv.setDateInvoiced(DateInv);
	      			inv.setC_DocType_ID(c_doctype_id);
	      			if(description != null && !description.equals("null"))
	      				inv.setDescription(description);
	      			if(AD_User_ID == 0)
  						inv.setAD_User_ID(1000000);
  					else
  						inv.setAD_User_ID(AD_User_ID);
	      			
	      			inv.setC_Currency_ID(322);
	      			
	      			inv.setUser2_ID(location_ID);
	      			
	      			inv.setT_LetterOfCredit_ID(LCRef_ID);
	      			inv.setT_ProformaInvoice_ID(piref_ID);
	      			if(asset_ID > 0) {
	      				inv.set_ValueOfColumn("A_Asset_ID", asset_ID);
	      			}
	      			if(vehicle_info_id > 0) {
	      				inv.set_ValueOfColumn("Vehicle_Info_ID", vehicle_info_id);
	      			}	      			

	      			boolean isSaveInv=inv.save();
	      			int mSInvId=inv.get_ID();

	      			if(!isSaveInv)
	      			{
	      				isCommit=false;
	      				info=info+"Invoice not saved For BP : "+bp.getValue()+"-"+bp.getName()
	      				+" <br>"+inv.getProcessMsg();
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
	      			HashMap advPayList=new HashMap();
	      			Boolean isPayCreated=false;
	      			BigDecimal payAmt=Env.ZERO;
	      			
	      			int s_ID=0;
	      			int f_ID=0;
	      			
					for(int i=0;i<invlist.size() && (isCommit == true);i++) {
						Vector line=(Vector)invlist.get(i);
						int bpartner_ID = (Integer)line.get(0);
						int charge_ID = (Integer)line.get(1);
						boolean creditCheck=(Boolean)line.get(2);
						WNumberEditor dAmtField =(WNumberEditor) line.get(3);
						WNumberEditor cAmtField =(WNumberEditor) line.get(4);
						int payment_ID = (Integer)line.get(5);
						MCharge ch=new MCharge(Env.getCtx(),charge_ID,null);
						
						BigDecimal invAmt=Env.ZERO;
						
						if(creditCheck)
							invAmt=((BigDecimal)cAmtField.getValue()).negate();
						else
							invAmt=(BigDecimal)dAmtField.getValue();
						
						if(payment_ID > 0) {
							/*Vector advLine=new Vector();
							advLine.add(payment_ID);
							advLine.add(invAmt);
							advPayList.add(advLine);*/
							
							if(advPayList.containsKey(payment_ID))
							{
								BigDecimal prev_invAmt=(BigDecimal)advPayList.get(payment_ID);
								BigDecimal newInvAmt=prev_invAmt.add(invAmt);
								advPayList.put(payment_ID,newInvAmt);
							}else{
								advPayList.put(payment_ID,invAmt);
							}
						}
						else {
							payAmt=payAmt.add(invAmt);
						}
						
						if(!isProvisionfield.isChecked() && payment_ID <= 0 && invAmt.compareTo(Env.ZERO) > 0)
						{
							isPayCreated=true;
						}

						MInvoiceLine mInvoiceLine=new MInvoiceLine(Env.getCtx(),0,get_TrxName());	      				
	      				mInvoiceLine.setC_Invoice_ID(mSInvId);
	      				mInvoiceLine.setC_Charge_ID(charge_ID);
	      				mInvoiceLine.setQtyInvoiced(Env.ONE);
	      				mInvoiceLine.setQtyEntered(Env.ONE);
	      				mInvoiceLine.setPriceActual(invAmt);
	      				mInvoiceLine.setPriceEntered(invAmt);
	      				mInvoiceLine.setPriceList(invAmt);
	      				mInvoiceLine.setPriceLimit(invAmt);
	      				mInvoiceLine.setLine(invlLineNo);
	      				
	      				int segment_ID =(Integer)line.get(7);
	      				s_ID=segment_ID;
	      				
	    				int Function_ID = (Integer)line.get(8);
	    				f_ID =Function_ID;
	    				
	    				mInvoiceLine.setC_Activity_ID(segment_ID);
	    				mInvoiceLine.setUser1_ID(Function_ID);
	      				
	      				boolean isSave_InvLine=mInvoiceLine.save();
	      				
	      				if(!isSave_InvLine){
  							info=info+"Invoice Line Not Saved for BP : "+bp.getValue()+"-"+bp.getName()
  									+ " Charge : "+ch.getName();
  							isCommit = false;
  						} 			
	      				invlLineNo=invlLineNo+10;
					}
					
					//================additional line
					MCharge ch=new MCharge(Env.getCtx(),dr_charge_ID,null);
					if(bpMapSCA.containsKey(C_BPartner_ID)) {
						
						BigDecimal dbamount  = (BigDecimal) bpMapSCA.get(C_BPartner_ID);
						BigDecimal invAmt=dbamount.abs();
						
						MInvoiceLine mInvoiceLine=new MInvoiceLine(Env.getCtx(),0,get_TrxName());	      				
	      				mInvoiceLine.setC_Invoice_ID(mSInvId);
	      				mInvoiceLine.setC_Charge_ID(dr_charge_ID);
	      				mInvoiceLine.setQtyInvoiced(Env.ONE);
	      				mInvoiceLine.setQtyEntered(Env.ONE);
	      				mInvoiceLine.setPriceActual(invAmt);
	      				mInvoiceLine.setPriceEntered(invAmt);
	      				mInvoiceLine.setPriceList(invAmt);
	      				mInvoiceLine.setPriceLimit(invAmt);
	      				mInvoiceLine.setLine(invlLineNo);
	      				
	      				mInvoiceLine.setC_Activity_ID(s_ID);
	    				mInvoiceLine.setUser1_ID(f_ID);
	      				
	      				boolean isSave_InvLine=mInvoiceLine.save();
	      				
	      				if(!isSave_InvLine){
  							info=info+"Invoice Line Not Saved for BP : "+bp.getValue()+"-"+bp.getName()
  									+ " Charge : "+ch.getName();
  							isCommit = false;
  						} 			
	      				invlLineNo=invlLineNo+10;
					}
					
					//=============================
					
	      			if(isCommit){
	      				boolean isProcessed=inv.processIt(inv.DOCACTION_Complete);
	      				if(isProcessed == false){
							info=info+"<br><font color=red> @ERROR@ Invoice No : "+invNo+" can not be completed"
									+ " For BP : "+bp.getValue()+"-"+bp.getName()+".</font>";
							isCommit=false;
						}else {
							if(!inv.save()) {
								
								info=info+"<br><font color=red> @ERROR@ Invoice No : "+invNo+" can not be completed"
										+ " For BP : "+bp.getValue()+"-"+bp.getName()+".</font>";
								isCommit=false;
							}else {
								info = "Save Successfully. Invoice No : "+invNo;
								givenMovementList_msg=givenMovementList_msg+
									    "<td ><font size=1>"+invNo+"</font></td>"
										;
							}
						}
	      			}	      			
	      			
	      			//=====Payment Entry 
	      			if(!isProvisionfield.isChecked() && isPayCreated && isCommit) {
	        			Timestamp Datepay=(Timestamp)datePayField.getValue();

	      				MPaymentExt pay=new MPaymentExt(Env.getCtx(), 0, get_TrxName());
						pay.setAD_Org_ID(AD_Org_ID);	
						pay.setC_DocType_ID(pay_c_doctype_id);
						pay.setC_BPartner_ID(C_BPartner_ID);
						pay.setDocStatus(pay.DOCSTATUS_Drafted);
						pay.setDocAction(pay.DOCACTION_Complete);
						pay.setDateAcct(Datepay);
						pay.setDateTrx(Datepay);
						pay.setC_BankAccount_ID(C_Bank_Account_ID);
						pay.setAD_OrgTrx_ID(AD_Org_ID); 
						pay.setDescription("Auto Created From Invoice");
						pay.setC_Currency_ID(322); //BDT
						pay.setPayAmt(payAmt);
						pay.setC_Invoice_ID(inv.getC_Invoice_ID());
						if(description != null && !description.equals("null"))
							pay.setDescription(description);
						
						pay.setT_LetterOfCredit_ID(LCRef_ID);
						pay.setT_ProformaInvoice_ID(piref_ID);

						boolean isSaveSO=pay.save();
						int paymentId=pay.get_ID();
						
						if(!isSaveSO)
						{
							isCommit=false;
							info=info+"\n<font color=red size=3>Error : Payment not saved.<font>";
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
									givenMovementList_msg=givenMovementList_msg+
										    "<td ><font size=1>"+pay.getDocumentNo()+"</font></td>"
											+"</tr>"
										    ;
								}
							}
							else{
								isCommit=false;
								info=info+"\n<font color=red size=3>Error : Payment :"+pay.getDocumentNo()+" Not In Progress.\n";
							}
							
						}
	      			}
	      			else {
	      				givenMovementList_msg=givenMovementList_msg+
							    "<td ><font size=1></font></td>"
								+"</tr>"
							    ;
	      			}
	      			
	      			//====End Payment Entry
	      			
	      			//====Allocation With Adv Payment====
	      			boolean isHeaderSave=false;
	      			MAllocationHdr alloc= null;
	      			BigDecimal totalallocatedAmt=Env.ZERO;
      				BigDecimal inv_unAllocatedAmt=inv.getGrandTotal().subtract(getAllocatedAmount(inv.getC_Invoice_ID()));

	      			if( advPayList.size() > 0 && isCommit && totalallocatedAmt.compareTo(inv_unAllocatedAmt) < 0) {
	      				//for(int j=0; j<advPayList.size();j++) {
          				Iterator advIterator = advPayList.keySet().iterator(); 
          				while( advIterator. hasNext() )
          				{
          					int payID=(Integer)advIterator.next();
          	  				BigDecimal allocateAmt=(BigDecimal)advPayList.get(payID);     	  				
          	  				MPayment pay=new MPayment(Env.getCtx(),payID,null);
          	  				
		      				/*Vector advLine=(Vector)advPayList.get(j);
		      				int payID=(Integer)advLine.get(0);
		      				BigDecimal allocateAmt=(BigDecimal)advLine.get(1);
		      				MPayment pay=new MPayment(Env.getCtx(),payID,null);*/
		      				
		      				BigDecimal invEligibleAmt=inv_unAllocatedAmt.subtract(totalallocatedAmt);
		      				BigDecimal pay_unAllocatedAmt=pay.getPayAmt().subtract(getAllocatedPayAmount(payID));

		      				if(invEligibleAmt.compareTo(Env.ZERO) <= 0)
		      					break;
		      				if(pay_unAllocatedAmt.compareTo(Env.ZERO) <= 0)
		      					continue;
		      				
		      				if(invEligibleAmt.compareTo(allocateAmt) <= 0)
		      					allocateAmt=invEligibleAmt;
		      				
		      				if(pay_unAllocatedAmt.compareTo(allocateAmt) <= 0)
		      					allocateAmt=pay_unAllocatedAmt;
		      					
		      				
		      				if(!isHeaderSave && isCommit !=false){
								alloc = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
								alloc.setAD_Org_ID(inv.getAD_Org_ID());
								alloc.setC_Currency_ID(322); //BDT
								alloc.setDateAcct(DateInv);
								alloc.setDateTrx(DateInv);
								boolean isAllocSave=alloc.save();
								if(isAllocSave){
									isHeaderSave=true;
								}
								else{
									info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
									isCommit=false;
								}
							}
							
							if(isHeaderSave && alloc!= null && alloc.getC_AllocationHdr_ID() >0 && isCommit !=false){
								MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
								aLine.setAD_Org_ID(inv.getAD_Org_ID());
								aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
								aLine.setC_BPartner_ID(C_BPartner_ID);
								aLine.setC_Invoice_ID(inv.getC_Invoice_ID());
								aLine.setDateTrx(DateInv);							
								aLine.setC_Payment_ID(payID);
								aLine.setAmount(allocateAmt.negate());
								aLine.setWriteOffAmt(Env.ZERO);
								if(!aLine.save()){
									info=info+"\n<font color=red size=3>Error :Allocation Line not saved for inv : "+inv.getDocumentNo()+"</font>";
									isCommit=false;
								}
								else {
									totalallocatedAmt=totalallocatedAmt.add(allocateAmt);
								}
							}
		      			}
	      				
	      				if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){
	    					String docstatus=alloc.completeIt();
	    					if(docstatus.equals(alloc.DOCSTATUS_Completed)){
	    						alloc.setDocStatus(docstatus);
	    						if(!alloc.save()){
	    							info=info+"Allocation header not saved";
	    							isCommit=false;
	    						}
	    					}
	    					else{
	    						info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
	    						isCommit=false;
	    					}
	    				}
	      			}
	      			
				}

				givenMovementList_msg=givenMovementList_msg+
					    "</table><table>"
					    ;
		      	if (isCommit == true)
				{
					trx.commit();
					//info = "Save Successfully. Invoice No : "+invNo;
					FDialog.info(m_WindowNo, form, "Message", givenMovementList_msg);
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
				FDialog.error(m_WindowNo, form, "Message", info+e.getMessage());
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

	private BigDecimal getAllocatedAmount(int C_Invoice_ID)
	{
		BigDecimal alloacted=Env.ZERO;
		
		String sql = " Select abs(sum(al.amount))"
				    +" from 	C_invoice inv"
				    +" join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
				    +" join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				    +" where inv.C_Invoice_ID="+C_Invoice_ID+" and ah.docstatus in ('CO','CL') ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					alloacted=rs.getBigDecimal(1);
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return alloacted;
	}
	
	private BigDecimal getAllocatedPayAmount(int C_Payment_ID)
	{
		BigDecimal alloacted=Env.ZERO;
		
		String sql = " Select abs(sum(al.amount))"
				    +" from 	C_Payment inv"
				    +" join C_AllocationLine al on (inv.C_Payment_ID=al.C_Payment_ID)"
				    +" join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				    +" where inv.C_Payment_ID="+C_Payment_ID+" and ah.docstatus in ('CO','CL') ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		try {
			pstmt = DB.prepareStatement(sql.toString(),null);
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					alloacted=rs.getBigDecimal(1);
			}
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return alloacted;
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
					int loc=i;
					try {
						FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
								if(result)
								{
									m_selectionList.remove(loc);
									m_detailList.remove(loc);
									totalDrAmt= Env.ZERO;
									totalCrAmt= Env.ZERO;
									
									Iterator iterator = bpMap.keySet().iterator();
									int cnt=0;
									while( iterator. hasNext())
									{
										int key=(Integer)iterator.next();
										cnt=cnt+1;

										ArrayList cmList=(ArrayList)bpMap.get(key);
										
										for(int i=0; i<cmList.size();i++) {
											
											Vector hline=(Vector)cmList.get(i);
											int bpartner_ID = (Integer)hline.get(0);
											int charge_ID = (Integer)hline.get(1);
											boolean creditCheck=(Boolean)hline.get(2);
											WNumberEditor dAmtField1 =(WNumberEditor) hline.get(3);
											WNumberEditor cAmtField1 =(WNumberEditor) hline.get(4);
											int payment_ID = (Integer)hline.get(5);
											Checkbox hdb=(Checkbox)hline.get(6);
											
											if(source == hdb && isSelectionSelected(hdb)) {						    					
						    					cmList.remove(i);					    					
						    				}
										}
										if(cmList == null || cmList.size()<= 0) {
											bpMap.remove(key);
											break;
										}
									}
									
									addDisplayAfterDelete();
									//TotalDrField.setValue(""+df.format(totalDrAmt.setScale(2, BigDecimal.ROUND_HALF_UP)));
									//TotalCrField.setValue(""+df.format(totalCrAmt.setScale(2, BigDecimal.ROUND_HALF_UP)));
									
									if(totalDrAmt.compareTo(Env.ZERO) == 0)
										TotalDrField.setValue("0.00");
									else
										TotalDrField.setValue(""+df.format(totalDrAmt.setScale(2, BigDecimal.ROUND_HALF_UP)));

									if(totalCrAmt.compareTo(Env.ZERO) == 0)
										TotalCrField.setValue("0.00");
									else
										TotalCrField.setValue(""+df.format(totalCrAmt.setScale(2, BigDecimal.ROUND_HALF_UP)));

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
		}
	}
	
	private void clearAll(){			
			c_currency_id=0;
            c_doctype_id=0;
            C_BPartner_ID=0;
            advPayment_ID=0;
			//productSearch.setValue(null);
            docTypeField.setValue(null);
            dateInvoicedField.setValue(null);
            advPayField.setValue(null);
          //  BPartnerField.setValue(null);
            BPartnerSearchField.setValue(null);
			stpriceField.setValue(null);
			paydocTypeField.setValue(null);
			pay_c_doctype_id=0;
			datePayField.setValue(null);
			C_Bank_Account_ID=0;
			bankAccField.setValue(null);
			ad_ref_List_ID=0;
			instrumentField.setValue(null);
			descriptiont.setValue("");
			isProvisionfield.setSelected(true);
			addReqList();
			
			totalAmt=Env.ZERO;
			totalDrAmt = Env.ZERO;
			TotalDrField.setValue("");
			totalCrAmt = Env.ZERO;
			TotalCrField.setValue("");
			
			C_Charge_ID=0;
			chargeSearchField.setValue(null);
			
			m_detailList.clear();
			m_selectionList.clear();
			bpMap.clear();
			
			locationField.setValue(null);
			location_ID=0;
			
			Segment_ID = 0;
			activityField1.setValue(null);
			function_ID = 0;
			functionField.setValue(null);
			
			piref_ID=0;
			KeyNamePair[] PIRefFieldKeyNamePair = getPIRef();
			PIRefField.removeAllItems();
			for (int i = 0; i < PIRefFieldKeyNamePair.length; i++) {
				PIRefField.appendItem(PIRefFieldKeyNamePair[i].getName(), PIRefFieldKeyNamePair[i]);
			}

			LCRef_ID=0;
			KeyNamePair[] LCRefFieldKeyNamePair = getLCRef();
			LCRefField.removeAllItems();
			for (int i = 0; i < LCRefFieldKeyNamePair.length; i++) {
				LCRefField.appendItem(LCRefFieldKeyNamePair[i].getName(), LCRefFieldKeyNamePair[i]);
			}
			
			vehicle_info_id = 0;
			vehicleSearch.setValue(null);
			asset_ID = 0;
			assetSearch.setValue(null);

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
				//+ " b.name||'-'||accountno as bankAcc"
				+ " ba.name  as bankAcc"
				+ "  from C_BankAccount ba "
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
	private KeyNamePair[] getBPGroup()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
        int AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());

		String sql = ""
				+" Select C_BP_Group_ID,name from "
				+" C_BP_Group  "
				+" WHERE isActive='Y' and AD_Client_ID="+AD_Client_ID+" "
				+" order by name" ;
		return DB.getKeyNamePairs(sql, true);	
		
	}
	
	private KeyNamePair[] getLocation()
	{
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
		
	}	//	getDocType
	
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
	
	private KeyNamePair[] getLCRef() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select c.T_LetterOfCredit_ID,c.lcno "
				+ " from T_LetterOfCredit c "
				+ " where  c.ad_client_id=" + AD_Client_ID
			//	+" and docstatus in ('CO','CL') "
				+ " and isActive='Y' "
				+ " order by c.lcno ";

		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getPIRef() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select c.T_ProformaInvoice_ID,c.pi_no "
				+ " from T_ProformaInvoice c "
				+ " where  c.ad_client_id=" + AD_Client_ID
			//	+" and docstatus in ('CO','CL') "
				+ " and isActive='Y' "
				+ " order by c.pi_no ";

		return DB.getKeyNamePairs(sql, true);
	}
	
	private int getAD_Column_ID(String tableName, String columnName){
		int AD_Column_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = ""
			+" Select c.ad_column_id from ad_table t" +
			" join ad_column c on(t.ad_table_id = c.ad_table_id)" +
			" where t.tablename = '"+tableName+"' and c.columnname = '"+columnName+"' ";
		log.fine("InvSQL=" + sql.toString());
			try
			{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next())
				{
					AD_Column_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return AD_Column_ID;
	}
	
	private int getAD_Reference_ID(String tableName, String columnName){
		int AD_Reherence_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = "" +
			" Select r.ad_reference_id from ad_table t " +
			" join ad_column c on(t.ad_table_id = c.ad_table_id) " +
			" join ad_reference r on (c.ad_reference_value_id = r.ad_reference_id) " +
			" where t.tablename = '"+tableName+"' and c.columnname = '"+columnName+"' ";
		log.fine("InvSQL=" + sql.toString());
			try
			{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next())
				{
					AD_Reherence_ID = rs.getInt(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return AD_Reherence_ID;
	}

	//end
}
