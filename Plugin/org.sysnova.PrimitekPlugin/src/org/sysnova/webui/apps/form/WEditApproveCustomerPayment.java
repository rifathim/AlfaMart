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

/***********************************************************************
 * 																		*
 * @work- This form to create payment for one or more than one invoice  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 10 , 2017 									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.AdempiereWebUI;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Datebox;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttachment;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MRefList;
import org.compiere.model.MUser;
//import org.compiere.model.X_T_ChequeBookPages;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.model.MPaymentExt;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;

/*
 * Author: Ayesha
 */
public class WEditApproveCustomerPayment extends CustomViewFormFactory implements IFormController,EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public ADForm getForm() {
	return form;
	}

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WEditApproveCustomerPayment.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WPaymentForEachInvoice";
		
	int orgID=0; 
	int m_C_BPartner_ID=0;
	
	private String info="";
	    
	Grid productLayout = new Grid();
	
	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	
	private Groupbox grptotalPanel = new Groupbox();		
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();

	//=====Schedule Info========
	private Label orgLabel = new Label();
	//private WEditor orgField;
	private WTableDirEditor orgField;
	
	private Label bankAccLabel = new Label("Bank Account");
	//private Listbox bankAccField = new Listbox();
	
	private Label DocLabel = new Label("Document Type");
	private Listbox DocField = new Listbox();
	
	private Label trxDateLabel = new Label("Payment Date");
	private WDateEditor trxDateField = new WDateEditor();

	private Label bpartnerLabel = new Label("Vendor");//new Label("Business Partner");
	private WSearchEditor bpartnerField = null;
	
	private Label payAmtLabel = new Label("Payment Amount");
	private WNumberEditor payAmtField = new WNumberEditor();
	
	private Label actualPayAmtLabel = new Label("Actual Payment Amount");
	private WNumberEditor actualPayAmtField = new WNumberEditor("actualPayAmtField", false, false, true, DisplayType.Quantity, "");;

	private Label invLabel = new Label("Invoice");
	//private WSearchEditor invField = null;
	private Textbox invField = new Textbox();

	private Label payToLabel = new Label("Pay To");
	private Textbox payToField = new Textbox();
	
	private Label descLabel = new Label("Description");
	private Textbox descField = new Textbox();
	
	private Label billNoLabel = new Label("Ref. No");
	private Textbox billNoField = new Textbox();
	
	private Label invPayAmtLabel = new Label("Amount");
	private WNumberEditor invPayAmtField = new WNumberEditor ("invPayAmtField", false, false, true, DisplayType.Quantity, "");
	
	private Label invTotalLabel = new Label("Invoice Amount");
	private Label invTotalField = new Label();
	
	private Label unpaid_invTotalLabel = new Label("Unallocated Amount");
	private Label unpaid_invTotalField = new Label();
	
	private Label salesRepLabel = new Label("User");// new Label("Sales Rep");
	private Label salesRepField = new Label();
	
	
	private Checkbox allSelectField = new Checkbox();
		
	int C_Bank_Account_ID=0;
	int C_Activity_ID=0;
	int AD_TrxOrg_ID=0;
	int C_Invoice_ID=0;
	int C_Charge_ID=0;
	int AD_Org_ID=0;
	int C_DocType_ID=0;
	BigDecimal invPayamt = Env.ZERO;

	int statusID=0; 
	boolean isSave=false; 
	String versionNo="";

	String sa;
	Textbox amnt=new Textbox();
	BigDecimal total=Env.ZERO;
	BigDecimal t=Env.ZERO;
	BigDecimal gt=Env.ZERO;
	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.##");
	
	HashMap hm=new HashMap();	
	////////////////////////////////////
	private Label salesRepField2 = new Label("");
	int loginUser_ID=0;
	int AD_Client_ID=0;
	int Sales_Rep_ID=0;
	private WTableDirEditor bpartnerSearch = null;	
	private Label instrumentLabel = new Label("Instr Type");
	private Listbox instrumentField = new Listbox();	
	private Label instrDateLabel = new Label("Instrument Date");
	private WDateEditor instrDateField = new WDateEditor();		
	private Label branchLabel = new Label("Branch");
	//private Listbox branchField = new Listbox();
	private Textbox branchField = new Textbox();	
	int T_Bank_ID =0;
	int T_BankBranch_ID=0;	
	String refno="";
	private Button bFile = new Button();	
	private Label bankLabel = new Label("Bank");
	private Listbox bankField = new Listbox();	
	int tenderno=0;
	int C_bank_ID=0;	
	int ad_ref_List_ID=0;	
	private MAttachment m_attachment = null;		
	private Label createdQLabel = new Label("Date Range");
	private Datebox createdQFrom = new Datebox();
	private Datebox createdQTo = new Datebox();	
	private Listbox regionListField = new Listbox();	
	private Label regionLabel = new Label("Area");	
	int region_ID =0;
	private ArrayList paymentLabelList = new ArrayList();	
	private ArrayList allpayList= new ArrayList();	
	HashMap hm_bankAcct=new HashMap();
	int Selected_C_Bank_Account_ID=0;
	private ArrayList m_bankAcctList = new ArrayList();
	
	int C_BP_Group_ID=0;
	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();	
	
	private ArrayList m_printbtnList = new ArrayList();
	private ArrayList m_voidbtnList = new ArrayList();
	ArrayList reversebtnList=new ArrayList();
	/////////////////////////////////////////////////////////////
	private Label TotalLabel = new Label("Total Amount");
	private Label TotalField = new Label();

	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;
	/////////////////////////////////////////////////////////////
	
	
	
	//==========================================================

	
	public WEditApproveCustomerPayment()
	{
	
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 loginUser_ID=Env.getAD_User_ID(Env.getCtx());
			 AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			 AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
			 
			 dynParameter();
			
			 if(AD_Org_ID <= 0){
					FDialog.error(m_WindowNo, form, "Error", " Don't Login with * Organization .");
					return;
			 }

			 int StatusID =getStatusID();

			 createMainPanel();
			 createSelectionPanel();
			 
			 addPayment();
			 getARDocType();
			 allpayList=getAllpayList();
			 for(int i=0;i<allpayList.size();i++){
				int C_Payment_ID=(Integer)allpayList.get(i);
		        addPaymentINFO(C_Payment_ID,i);					
			 }
			 TotalField.setValue(df.format(totalAmt));
			 
			 confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Date set to Login Date
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));	
		instrDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));	
		
		//Org
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerField.addValueChangeListener(this);
		
		//  BPartner
		/*int AD_Column_ID_inv = 3484;        //  C_BPartner.C_BPartner_ID
		MLookup lookupInv = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID_inv, DisplayType.Search);
		invField = new WSearchEditor("C_Invoice_ID", true, false, true, lookupInv);
		invField.addValueChangeListener(this);*/
					
		MUser user = new MUser(Env.getCtx(),loginUser_ID, null );
		
		MLookup partnerL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2893 /* C_bpartner.C_bpartner_ID*/,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 192 /* C_BPartner Customers */,
				false, "");
		bpartnerSearch= new WTableDirEditor("C_BPartner_ID", true, false, true,partnerL);
		bpartnerSearch.addValueChangeListener(this);
		
		df.setMaximumFractionDigits(2);
		df.setMinimumFractionDigits(2);
		
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org"); //17 June 09


		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		//row1.setSpans("1,3");
		AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
		orgField.setValue(AD_Org_ID);
		orgLabel.setStyle("font-weight: bold");
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);
		ZKUpdateUtil.setHflex(orgField.getComponent(), "true");
		
		bpgLabel.setStyle("font-weight: bold");
		row1.appendCellChild(bpgLabel,1);
		bpgField.setRows(1);
		bpgField.setMold("select");
		KeyNamePair[] bpgFieldKeyNamePair = getBPGroup();

		for (int i = 0; i < bpgFieldKeyNamePair.length; i++)
		{
			bpgField.appendItem(bpgFieldKeyNamePair[i].getName(), bpgFieldKeyNamePair[i]);
		}
		row1.appendCellChild(bpgField,2);
		bpgField.setStyle("width:180px");
		bpgField.addActionListener(this);
		
		bpartnerLabel.setStyle("font-weight: bold");
		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerSearch.getComponent(),2);
		ZKUpdateUtil.setHflex(bpartnerSearch.getComponent(), "true");
		
		//row1.appendCellChild(regionLabel,1);
		regionListField.setRows(1);
		regionListField.setMold("select");
		KeyNamePair[] regionListFieldKeyNamePair = getregion();

		for (int i = 0; i < regionListFieldKeyNamePair.length; i++)
		{
			regionListField.appendItem(regionListFieldKeyNamePair[i].getName(), regionListFieldKeyNamePair[i]);
		}
	//	row1.appendCellChild(regionListField,2);
		regionListField.addActionListener(this);
		regionListField.setEnabled(true);
		regionListField.setWidth("150px");
		
		createdQLabel.setStyle("font-weight: bold");
		row1.appendCellChild(createdQLabel,1);
		Hbox hbox = new Hbox();
		hbox.appendChild(createdQFrom);
		hbox.appendChild(createdQTo);
		row1.appendCellChild(hbox,2);
		createdQFrom.addEventListener(Events.ON_CHANGE, this);
		createdQTo.addEventListener(Events.ON_CHANGE, this);
		
		
		/*
		
		row1.appendCellChild(salesRepLabel,1);
		//salesRepLabel.setStyle("font-weight:bold;font-size:11px");
		row1.appendCellChild(salesRepField2,2);
		
		Sales_Rep_ID=loginUser_ID; //Env.getAD_User_ID(Env.getCtx());
		if(loginUser_ID == 0){
			salesRepField2.setValue("System");
		}
		if(loginUser_ID > 0){
			MUser usr=new MUser(Env.getCtx(),Sales_Rep_ID,null);
			salesRepField2.setValue(usr.getValue()+"-"+usr.getName());
		}
		
		row1.appendCellChild(trxDateLabel,1);
		row1.appendCellChild(trxDateField.getComponent(),3);
		
		
		
		row1 = rows.newRow();		
		row1.appendCellChild(bankAccLabel,1);
		bankAccField.setRows(1);
		bankAccField.setMold("select");
		KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();
		Object bankAccFieldvalue =null;
		getdefaultBankAcct_ID();
		for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
		{
			bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
			
			
			bankAccFieldvalue= bankAccFieldKeyNamePair[i].getKey();
			int Bank_Account_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
			
			if(defaultBankAcct_ID ==Bank_Account_ID) {
				bankAccField.setSelectedIndex(i);
				C_Bank_Account_ID = Bank_Account_ID;
			}
			
		}
		row1.appendCellChild(bankAccField,3);
		bankAccField.addActionListener(this);
		bankAccField.setStyle("width:250px");
		
		
		
		
	
		instrumentField.setRows(1);
		instrumentField.setMold("select");
		instrumentField.setName("Instrument type");
		
		
		KeyNamePair[] refNamePair = getRef();
		
		for (int i = 0; i < refNamePair.length; i++)
		{
			instrumentField.appendItem(refNamePair[i].getName(), refNamePair[i]);
		}
		
		
		
		/*
		KeyNamePair[] shiftPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Check"));
		list.add(new KeyNamePair(2, "Credit Card"));
		list.add(new KeyNamePair(3, "Direct Deposit"));
		list.add(new KeyNamePair(4, "Direct Debit"));
		list.add(new KeyNamePair(5, "Account"));
		list.add(new KeyNamePair(6, "Cash"));
		
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        shiftPair=retValue;

		for (int i = 0; i < shiftPair.length; i++)
		{
			instrumentField.appendItem(shiftPair[i].getName(), shiftPair[i]);
		}*/
		
		/*
		row1.appendCellChild(instrumentLabel,1);
		row1.appendCellChild(instrumentField,3);
		instrumentField.setWidth("200px");
		instrumentField.addActionListener(this);
		instrumentField.addEventListener(Events.ON_SELECT, this);
		
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		row1.appendCellChild(instrDateLabel,1);
		row1.appendCellChild(instrDateField.getComponent(),3);
		
		
		row1.appendCellChild(bankLabel,1);
		bankField.setRows(1);
		bankField.setMold("select");
		KeyNamePair[] bankFieldKeyNamePair = getBank();
		
		for (int i = 0; i < bankFieldKeyNamePair.length; i++)
		{
			bankField.appendItem(bankFieldKeyNamePair[i].getName(), bankFieldKeyNamePair[i]);
		}
		row1.appendCellChild(bankField,2);
		bankField.addActionListener(this);
		bankField.setStyle("width:250px");
	
		
		
		row1.appendCellChild(branchLabel,1);
		row1.appendCellChild(branchField,3);
		branchField.setStyle("width:200px");
		/*branchField.setRows(1);
		branchField.setMold("select");
		KeyNamePair[] bKeyNamePair = getBankBranch();
		
		for (int i = 0; i < bKeyNamePair.length; i++)
		{
			branchField.appendItem(bKeyNamePair[i].getName(), bKeyNamePair[i]);
		}
		row1.appendCellChild(branchField,2);
		branchField.addActionListener(this);*/
		
		
		/*
		row1 = rows.newRow();
		
		row1.appendCellChild(billNoLabel,1);
		row1.appendCellChild(billNoField,3);
		billNoField.addEventListener(Events.ON_OK, this);
		billNoField.addEventListener(Events.ON_CHANGE, this);
		
		row1.appendCellChild(invPayAmtLabel,1);
		row1.appendCellChild(invPayAmtField.getComponent(),2);
		//invPayAmtField.setValue(Env.ZERO);
		invPayAmtField.addValueChangeListener(this);
		
		
		descLabel.setValue("Remarks");
		descField = new Textbox();
		descField.setValue("");
		descField.setMultiline(true);
		row1.appendCellChild(descLabel,1);
		descField.setStyle("width:250px;");
		row1.appendCellChild(descField,3);
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		row1 = rows.newRow();
		bFile.setLabel(Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile,3);
		
		/*
		
		row1.appendChild(DocLabel);
		DocField.setRows(1);
		DocField.setMold("select");
		KeyNamePair[] DocFieldKeyNamePair = getDocType();
		
		for (int i = 0; i < DocFieldKeyNamePair.length; i++)
		{
			DocField.appendItem(DocFieldKeyNamePair[i].getName(), DocFieldKeyNamePair[i]);
		}
		row1.appendChild(DocField);
		DocField.addActionListener(this);
		DocField.setStyle("width:100px");
		
		row1.appendChild(trxDateLabel);
		row1.appendChild(trxDateField.getComponent());
		
		row1.appendChild(billNoLabel);
		row1.appendChild(billNoField);
		billNoField.addEventListener(Events.ON_OK, this);
		billNoField.addEventListener(Events.ON_CHANGE, this);

		row1 = rows.newRow();

		row1.appendChild(invLabel);
	//	row1.appendChild(invField.getComponent());
		row1.appendChild(invField);
		invField.setWidth("200px");
		invField.addEventListener(Events.ON_OK, this);
		invField.addEventListener(Events.ON_CHANGE, this);

		//row1.appendChild(salesRepLabel);
		//row1.appendChild(salesRepField);
		
		row1.appendChild(invTotalLabel);
		row1.appendChild(invTotalField);
		
		row1.appendChild(unpaid_invTotalLabel);
		row1.appendChild(unpaid_invTotalField);
		
		row1.appendChild(invPayAmtLabel);
		row1.appendChild(invPayAmtField.getComponent());
		//invPayAmtField.setValue(Env.ZERO);
		invPayAmtField.addValueChangeListener(this);
		
		row1.appendChild(payAmtLabel);
		row1.appendChild(payAmtField.getComponent());
		payAmtField.setValue(Env.ZERO);
		payAmtField.setReadWrite(false);

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();		
		row1 = rows.newRow();
		
		//Description
		descLabel.setValue("Description");
		descField = new Textbox();
		descField.setValue("");
		descField.setMultiline(true);
		row1.appendChild(descLabel);
		descField.setStyle("width:950px;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendChild(descField);
		*/
		
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	private Grid totalgrid = new Grid();
	Rows prows1 = totalgrid.newRows();
	Row topRow1 = null;
	
	int defaultBankAcct_ID=0;
	private void getdefaultBankAcct_ID()
	{
		BigDecimal alloacted=Env.ZERO;
		
		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+" join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " where ba.ad_client_id="+AD_Client_ID+" and ba.AD_Org_ID="+AD_Org_ID+""
						+ " and ba.isdefault ='Y' "
				
				//+ " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+ " order by bankAcc ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if(rs.next()){
				
				defaultBankAcct_ID =rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}
	
	
	
	private KeyNamePair[] getBankAcc()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+" join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " where ba.ad_client_id="+AD_Client_ID+" and ba.AD_Org_ID="+AD_Org_ID
				//+ " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getBankAccDefault()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+" join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " where ba.ad_client_id="+AD_Client_ID+" and ba.AD_Org_ID="+AD_Org_ID+""
						+ " and ba.isdefault ='Y' "
				
				//+ " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql,true);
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
	private KeyNamePair[] getBankBranch()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+" join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " where ba.ad_client_id="+AD_Client_ID+" and ba.AD_Org_ID="+AD_Org_ID
				//+ " and ba.M_Warehouse_ID="+M_Warehouse_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getBank()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");

		String sql = " Select b.C_Bank_ID,b.name "
				+" from C_Bank b  "
				+ " where b.ad_client_id="+AD_Client_ID+" and b.AD_Org_ID="+AD_Org_ID
				+ " order by b.name  ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getDocType()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType "
				//+ " where docbasetype in ('APP','ARR') and ad_client_id="+AD_Client_ID
				+ " where docbasetype in ('ARR') and ad_client_id="+AD_Client_ID
				+ " order by name ";

		return DB.getKeyNamePairs(sql,true);
	}

	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		form.getChildren().clear();

		m_selectionList.clear();

		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		form.appendChild(grpSelectionPanel);
		form.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("Payment");
		//grpSelectionPanel.appendChild(c1);
		form.appendChild(grpSelectionPanel);
				
		Caption title2 = new Caption("Payment");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:77%; width:100%;left:0%;position:absolute; overflow:auto");
		form.appendChild(grptotalPanel);
		
		grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:85%;top:88%;");
		form.appendChild(grpTotal);
		
		confirmPanel.setStyle("height:30px; width:12.5%;top:90%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
		
	}	//	createMainPanel
	
	Label lblPayno=new Label("Payment No");
	Label lblDate =new Label("Payment Date");
	Label ccode =new Label("Customer Code");
	Label cname=new Label("Customer Name");
	Label lblInstrDate =new Label("Instrument Date");
	Label lblammount =new Label("Amount");
	
	String orderBy = null;
	int lblPayno_asc=0;
	int lblDate_asc=0;
	int ccode_asc=0;
	int cname_asc=0;
	int lblammount_asc=0;
	int lblInstrDate_asc=0;
	
	public void addPayment(){
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		
		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		hm.clear();
		hm_bankAcct.clear();
		paymentLabelList.clear();
		allpayList.clear();
		allSelectField.setSelected(false);
		m_bankAcctList.clear();
		
		m_printbtnList.clear();
		m_voidbtnList.clear();
		reversebtnList.clear();
		
		Caption title2 = new Caption("Payment");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:96%; width:100%;overflow:auto");
		summaryListPanel.appendChild(grptotalPanelLayout);
		
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(allSelectField,1);
		allSelectField.addActionListener(this);
		
		//lblPayno=new Label("Payment No");
		lblPayno.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(lblPayno,3);
		lblPayno.addEventListener(Events.ON_CLICK, this);
		//lblDate=new Label("Payment Date");
		lblDate.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(lblDate,2);
		lblDate.addEventListener(Events.ON_CLICK, this);
		//ccode=new Label("Customer Code");
		ccode.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(ccode,2);
		ccode.addEventListener(Events.ON_CLICK, this);
		//t=new Label("Customer Name");
		cname.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(cname,3);
		cname.addEventListener(Events.ON_CLICK, this);
		
		Label bankAccLabel = new Label("Account"); //Bank Account
		bankAccLabel.setStyle("font-weight:bold;color:blue;");
		productColRow.appendCellChild(bankAccLabel,4);
		
		
		//t=new Label("Instrument Date");
		lblInstrDate.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(lblInstrDate,2);
		lblInstrDate.addEventListener(Events.ON_CLICK, this);
		
		t=new Label("Mode"); //Instr. Type
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Instrument No.");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		//t=new Label("Amount");
		lblammount.setStyle("font-weight:bold;color:blue;cursor: pointer; text-decoration: underline;");
		productColRow.appendCellChild(lblammount,1);
		lblammount.addEventListener(Events.ON_CLICK, this);
		
		t=new Label("Remarks");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Print MR");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendCellChild(t,1);
		
		t=new Label("Void");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Reverse");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendCellChild(t,1);
		
				
		if(TotalRows !=null)
		{
			TotalRows.getChildren().clear();
		}
		if(TotalRow !=null)
		{
			TotalRow.getChildren().clear();
		}
		if(TotalListPanel !=null)
		{
			TotalListPanel.getChildren().clear();
		}
		
		//TotalListPanel.getChildren().clear();
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 10);
		TotalRow.appendCellChild(TotalField.rightAlign(), 2);
		totalAmt= Env.ZERO;
		TotalField.setValue(df.format(totalAmt));
		TotalField.setStyle("font-weight: bold");

	}
	private void addPaymentINFO (int C_Payment_ID,int sl)
	{
		productColRow =productRows.newRow();
		
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		
		cb = new Checkbox();
//		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
		
		Vector line=new Vector();
		
		MPaymentExt pay=new MPaymentExt(Env.getCtx(),C_Payment_ID,null);
 		
		DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
        String datePay = dateFormat.format(pay.getDateTrx());
        
		MBPartner bp=new MBPartner(Env.getCtx(),pay.getC_BPartner_ID(),null);

		String aa="";
		
		
		aa=pay.getDocumentNo();
        Label payLabel=new Label(aa);
        productColRow.appendCellChild(payLabel,3);
        payLabel.addEventListener(Events.ON_CLICK, this);
        payLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
        paymentLabelList.add(payLabel);
                
        aa=datePay;
        productColRow.appendCellChild(new Label(aa),2);
        
        aa=String.valueOf(bp.getValue());
        productColRow.appendCellChild(new Label(aa),2);
		
        aa=String.valueOf(bp.getName());
        productColRow.appendCellChild(new Label(aa),3);
        
        
        Object bankAccFieldvalue =null;
        Listbox bankAccField = new Listbox();
		bankAccField.setRows(1);
		bankAccField.setMold("select");
		KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();
		
		for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
		{
			bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
			
			bankAccFieldvalue= bankAccFieldKeyNamePair[i].getKey();
			int Bank_Account_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
			
			if(Bank_Account_ID ==pay.getC_BankAccount_ID()) {
				bankAccField.setSelectedIndex(i);
				//Bank_Account_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
				
			}
		}
		productColRow.appendCellChild(bankAccField,4);
//		productColRow.appendCellChild(new Label("TEst"),3);
		bankAccField.setEnabled(false);
		bankAccField.addActionListener(this);
		bankAccField.setStyle("width:200px");
		m_bankAcctList.add(bankAccField);
		
        
        if(pay.getInstrumentDate()!=null) {
        	datePay = dateFormat.format(pay.getInstrumentDate());
	        aa=datePay;
	        productColRow.appendCellChild(new Label(aa),2);
        }else {
        	aa="";
	        productColRow.appendCellChild(new Label(aa),2);
        	
        }
        
        
        aa = getStringtender(pay.getTenderType());
        
       // aa=pay.getTenderType();
        productColRow.appendCellChild(new Label(aa),1);
        
        aa=pay.getReferenceNo();
        productColRow.appendCellChild(new Label(aa),2);
        
        DecimalFormat df = new DecimalFormat("##,##,###.##");
        df.setMinimumFractionDigits(2);
        aa=df.format(pay.getPayAmt());
        productColRow.appendCellChild(new Label(aa).rightAlign(),1);
		totalAmt = totalAmt.add(pay.getPayAmt());

        aa=pay.getDescription();
        productColRow.appendCellChild(new Label(aa),2);
        
        Button addBtn1 = new Button("Print");
        String tooltiptext="Print Report .";
		addBtn1.setTooltiptext(tooltiptext);
		addBtn1.addEventListener(Events.ON_CLICK, this);
		addBtn1.setStyle("height: 20px; width:70px; left:01px; color: red;font-weight:bold");
		//addBtn1.setImage(ThemeManager.getThemeResource("images/Delete24.png"));
		addBtn1.setEnabled(false);
		//productColRow.appendCellChild(addBtn1,1);
		m_printbtnList.add(addBtn1);
		
		Button voidBtn = new Button("Void");
        String tooltiptext1="Void Payment .";
        voidBtn.setTooltiptext(tooltiptext1);
        voidBtn.addEventListener(Events.ON_CLICK, this);
        voidBtn.setStyle("height: 20px; width:60px; left:01px; color: red;font-weight:bold");
		//addBtn1.setImage(ThemeManager.getThemeResource("images/Delete24.png"));
        voidBtn.setEnabled(false);
		productColRow.appendCellChild(voidBtn,1);
		m_voidbtnList.add(voidBtn);
		
		Listbox revereseListField = new Listbox();
        revereseListField.setWidth("80px");
        revereseListField.setRows(1);
        revereseListField.setMold("select");
        KeyNamePair[] shiftPair2 = null ;
		ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
		list2.add (new KeyNamePair(-1, "-Select-"));
		list2.add(new KeyNamePair(1, "Reverse Correct"));//Own Vehicle"));
		list2.add(new KeyNamePair(2, "Reverse Accrual"));
		KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
        list2.toArray(retValue2);
        shiftPair2=retValue2;

		for (int i = 0; i < shiftPair2.length; i++)
		{
			revereseListField.appendItem(shiftPair2[i].getName(), shiftPair2[i]);
		}
		//productColRow.appendCellChild(revereseListField,1);
		revereseListField.addActionListener(this);
		revereseListField.setEnabled(false);
		reversebtnList.add(revereseListField);      
        
        line.add(pay.getC_BPartner_ID());
		line.add(pay.getDateTrx());
		line.add(pay.getC_BankAccount_ID());
		line.add(pay.getDescription());
		line.add(pay.getPayAmt());
		line.add(pay.getTenderType());
		line.add(pay.getReferenceNo());
		line.add(pay.getC_Bank_ID());
		line.add(pay.getBranch());
		line.add(pay.getInstrumentDate());
		//line.add(pay.getT_ChequeBookPages_ID());

		hm.put(C_Payment_ID, line);

	}	//	addDisplay
	
	private BigDecimal getUnAllocatedAmount(int C_Invoice_ID)
	{
		BigDecimal alloacted=Env.ZERO;
		
		String sql = " Select abs(sum(al.amount+writeoffamt))"
				    +" from 	C_invoice inv"
				    +" join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
				    +" join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				    +" where inv.C_Invoice_ID="+C_Invoice_ID
				    +" and ah.docstatus in ('CO','CL','DR') ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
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
	
	private ArrayList getAllInvList()
	{
		ArrayList data1=new ArrayList();
		
		String sql = " Select distinct inv.C_invoice_ID,dateinvoiced"
				    +" from 	C_invoice inv"
				    +" join C_InvoiceLine invl on (invl.C_Invoice_ID=inv.C_Invoice_ID)"
				    +" where invl.C_Charge_ID="+C_Charge_ID+" and inv.docstatus in ('CO','CL') and inv.isSotrx='Y' and inv.isPaid='N'"
				    +" and inv.AD_Org_ID in "
				    +" (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
				    +" SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+AD_Org_ID
				    +" UNION "
				    +" SELECT org.ad_org_id, org.parent_org_id "
				    +" FROM included_ad_orginfo orgr, ad_orginfo org "
				    +" WHERE orgr.ad_org_id = org.parent_org_id) "
				    +" SELECT ad_org_id "
				    +" FROM included_ad_orginfo) " ;

		
		if(C_Activity_ID > 0){
			sql=sql+" and inv.C_Activity_ID = "+C_Activity_ID
				    +" order by dateinvoiced ";
		}
		else{
			sql=sql+" order by dateinvoiced ";
		}
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return data1;
	}
	
	private ArrayList getAllpayList()
	{
		ArrayList data1=new ArrayList();
		
		String extrawheresql="";
		
		Date date = null;
		Timestamp createdFrom = null;
		
		if (createdQFrom.getValue() != null)
		{
			date = createdQFrom.getValue();
			createdFrom = new Timestamp(date.getTime());
			extrawheresql=extrawheresql+" and pay.DateTrx >=  '"+createdFrom+"' ";
		}

		Timestamp createdTo = null;
		if (createdQTo.getValue() != null)
		{
			date = createdQTo.getValue();
			createdTo = new Timestamp(date.getTime());
			extrawheresql=extrawheresql+" and pay.DateTrx <=  '"+createdTo+"' ";
		}
		
		if(m_C_BPartner_ID >0) {
			
			extrawheresql=extrawheresql+" and pay.C_Bpartner_ID = "+m_C_BPartner_ID+" ";
		}
		
		if(region_ID>0) {
			
			extrawheresql=extrawheresql+ " and pay.C_Bpartner_ID in "+AreaCustomerQuery();
					/*+ "( select c.c_bpartner_ID from t_customerassignment c" + 
					" join c_salesregion sr on(sr.C_salesregion_id = c.territory_id ) " + 
					" where  sr.parentsalesregion_id= "+region_ID+" )";*/
			
		}
		if(C_BP_Group_ID >0) {	        	
			extrawheresql=extrawheresql+" and bp.C_BP_Group_ID ="+C_BP_Group_ID+" ";	        	
        }
		
		String sqlOrderBy="";
		
		if( orderBy != null && orderBy.equals("lblDate") ) {
			
			sqlOrderBy = " pay.DateAcct asc ";
			if (lblDate_asc == 1) 	sqlOrderBy = " pay.DateAcct desc";
		}
		else if( orderBy != null && orderBy.equals("ccode")){
			sqlOrderBy = " bp.value asc ";
			if (ccode_asc == 1) 	sqlOrderBy = " bp.value desc";
		}
		else if( orderBy != null && orderBy.equals("cname")){
			sqlOrderBy = " bp.name asc ";
			if (cname_asc == 1) 	sqlOrderBy = " bp.name desc";
		}
		else if( orderBy != null && orderBy.equals("lblInstrDate")){
			sqlOrderBy = " pay.instrumentdate asc ";
			if (lblInstrDate_asc == 1) 	sqlOrderBy = " pay.instrumentdate desc";
		}
		else if( orderBy != null && orderBy.equals("lblammount")){
			sqlOrderBy = " pay.payAmt asc ";
			if (lblammount_asc == 1) 	sqlOrderBy = " pay.payAmt desc";
		}
		else if( orderBy != null && orderBy.equals("lblPayno")){
			sqlOrderBy = " pay.DocumentNo asc ";
			if (lblPayno_asc == 1) 	sqlOrderBy = " pay.DocumentNo desc";
		}
		else {
			sqlOrderBy =  " pay.DocumentNo ";
		}
		
		
		String sql = " Select distinct pay.C_payment_ID, pay.DocumentNo,pay.DateAcct,bp.value, "
				+ " bp.name, pay.instrumentdate,pay.payAmt "
				    +" from 	C_payment pay "
				    + " join C_Bpartner bp on(bp.C_Bpartner_ID = pay.C_Bpartner_ID) "
				    + " where pay.AD_Org_ID = "+AD_Org_ID
				    +" and pay.Docstatus='DR' "  // +" and pay.Docstatus='IP' "
				    		+ " and pay.C_DocType_ID = "+C_DocType_ID;
		
		if(extrawheresql !=null && !extrawheresql.isBlank()) {
        	
        	sql=sql+extrawheresql;
        }
		sql=sql+" order by "+sqlOrderBy;//pay.DocumentNo ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		
		
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return data1;
	}
	
	private int invOrgCheckWithGivenOrg(int invID)
	{
		int ad_org_id=0;
		
		String sql = " Select inv.AD_org_ID"
				    +" from 	C_invoice inv"
				    +" where inv.C_Invoice_ID="+invID
				    +" and inv.AD_Org_ID in "
				    +" (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
				    +" SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+AD_Org_ID
				    +" UNION "
				    +" SELECT org.ad_org_id, org.parent_org_id "
				    +" FROM included_ad_orginfo orgr, ad_orginfo org "
				    +" WHERE orgr.ad_org_id = org.parent_org_id) "
				    +" SELECT ad_org_id "
				    +" FROM included_ad_orginfo) " ;

		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				ad_org_id=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return ad_org_id;
	}

	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (m_bankAcctList.contains(source)){

			int loc= m_bankAcctList.indexOf(source);
			Listbox bankAccField =(Listbox) m_bankAcctList.get(loc);
			
			ListItem listItembankAcc = bankAccField.getSelectedItem();
			Object bankAccFieldvalue =null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			Selected_C_Bank_Account_ID=0;

			if (listItembankAcc != null)
			{
				bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
				bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
				Selected_C_Bank_Account_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
			}
			
			if(Selected_C_Bank_Account_ID>0) {
				int C_Payment_ID=(Integer)allpayList.get(loc);
				hm_bankAcct.put(C_Payment_ID,Selected_C_Bank_Account_ID);
			}				
		}//===========for attachement
		
		else if(source==lblDate) {
			
			orderBy="lblDate";
			
			if(lblDate_asc==0)
				lblDate_asc=1;
			else
				lblDate_asc=0;
			
			addPayment();
			 
			 allpayList=getAllpayList();
			 for(int i=0;i<allpayList.size();i++){
				int C_Payment_ID=(Integer)allpayList.get(i);
		        addPaymentINFO(C_Payment_ID,i);					
			 }
			 TotalField.setValue(df.format(totalAmt));
		}
		else if(source==ccode) {
			
			orderBy="ccode";
			
			if(ccode_asc==0)
				ccode_asc=1;
			else
				ccode_asc=0;
			
			
			addPayment();
			 
			 allpayList=getAllpayList();
			 for(int i=0;i<allpayList.size();i++){
				int C_Payment_ID=(Integer)allpayList.get(i);
		        addPaymentINFO(C_Payment_ID,i);					
			 }
			 TotalField.setValue(df.format(totalAmt));
			
		}
		else if(source==cname) {
			
			orderBy="cname";
			
			
			if(cname_asc==0)
				cname_asc=1;
			else
				cname_asc=0;
			
			addPayment();
			 
			 allpayList=getAllpayList();
			 for(int i=0;i<allpayList.size();i++){
				int C_Payment_ID=(Integer)allpayList.get(i);
		        addPaymentINFO(C_Payment_ID,i);					
			 }
			 TotalField.setValue(df.format(totalAmt));
			
			
		}
		else if(source==lblPayno) {
			
			orderBy="lblPayno";
			
			
			if(lblPayno_asc==0)
				lblPayno_asc=1;
			else
				lblPayno_asc=0;
			
			addPayment();
			 
			 allpayList=getAllpayList();
			 for(int i=0;i<allpayList.size();i++){
				int C_Payment_ID=(Integer)allpayList.get(i);
		        addPaymentINFO(C_Payment_ID,i);					
			 }
			 TotalField.setValue(df.format(totalAmt));
			
			
		}
		else if(source==lblInstrDate) {
			
			orderBy="lblInstrDate";
			
			
			if(lblInstrDate_asc==0)
				lblInstrDate_asc=1;
			else
				lblInstrDate_asc=0;
			
			addPayment();
			 
			 allpayList=getAllpayList();
			 for(int i=0;i<allpayList.size();i++){
				int C_Payment_ID=(Integer)allpayList.get(i);
		        addPaymentINFO(C_Payment_ID,i);					
			 }
			 TotalField.setValue(df.format(totalAmt));
			
			
		}
		else if(source==lblammount) {
			
			orderBy="lblammount";
			
			
			if(lblammount_asc==0)
				lblammount_asc=1;
			else
				lblammount_asc=0;
			
			addPayment();
			 
			 allpayList=getAllpayList();
			 for(int i=0;i<allpayList.size();i++){
				int C_Payment_ID=(Integer)allpayList.get(i);
		        addPaymentINFO(C_Payment_ID,i);					
			 }	
			 TotalField.setValue(df.format(totalAmt));
		}
		else if(m_printbtnList.contains(source)) {
			
			
			int loc = m_printbtnList.indexOf(source);
			int C_Payment_ID=(Integer)allpayList.get(loc);

			Checkbox cb = (Checkbox)m_selectionList.get(loc);
			if(cb.isSelected()==false) {
				FDialog.error(m_WindowNo, form, "Error", "Select Record to Print .");
				confirmPanel.setEnabled("Ok", true);
				return;
			}
			MPayment pay=new MPayment(Env.getCtx(), C_Payment_ID, get_TrxName());
		
			try {
				FDialog.ask(m_WindowNo, form,"Print", "Do you want to Print Payment- "+pay.getDocumentNo()+"?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									printPayment(pay.getC_DocType_ID(),C_Payment_ID,pay.getDocumentNo());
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
		else if (reversebtnList.contains(source)) {
			
			
			int loc = reversebtnList.indexOf(source);
			int C_Payment_ID=(Integer)allpayList.get(loc);

			Checkbox cb = (Checkbox)m_selectionList.get(loc);
			if(cb.isSelected()==false) {
				FDialog.error(m_WindowNo, form, "Error", "Select Record to Reverse .");
				confirmPanel.setEnabled("Ok", true);
				return;
			}
			MPayment pay=new MPayment(Env.getCtx(), C_Payment_ID, get_TrxName());
		
			
			Listbox reverseentryItem =(Listbox)reversebtnList.get(loc);
			ListItem listItemwareHouse = reverseentryItem.getSelectedItem();
			Object wareHouseFieldvalue =null;
			KeyNamePair wareHouseFieldvalueKeyNamePair = null;
			int reverseno=0;

			if (listItemwareHouse != null)
			{
				wareHouseFieldvalueKeyNamePair = (KeyNamePair)listItemwareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldvalueKeyNamePair.getKey();
				reverseno=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			
			if(reverseno >0) {
								
				if(reverseno==1) {
					
					try {
						FDialog.ask(m_WindowNo, form,"Reverse Correct Confirmation", "Do you want to reverse Payment- "+pay.getDocumentNo()+" ?", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										try 
										{
											Reverse_Correct(C_Payment_ID);
										} 
										catch (Exception e) {
										// TODO: handle exception
										}
									}
									else {
									
										reverseentryItem.removeAllItems();
										KeyNamePair[] shiftPair2 = null ;
										ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
										list2.add (new KeyNamePair(-1, "-Select-"));
										list2.add(new KeyNamePair(1, "Reverse Correct"));//Own Vehicle"));
										list2.add(new KeyNamePair(2, "Reverse Accrual"));
										KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
								        list2.toArray(retValue2);
								        shiftPair2=retValue2;

										for (int i = 0; i < shiftPair2.length; i++)
										{
											reverseentryItem.appendItem(shiftPair2[i].getName(), shiftPair2[i]);
										}
									}
							}
						});
					} catch (Exception e1) {
						// TODO: handle exception
					}
										
				}else {
					
					
					try {
						FDialog.ask(m_WindowNo, form,"Reverse Accrual Confirmation", "Do you want to reverse Payment- "+pay.getDocumentNo()+" ?", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										try 
										{
											Reverse_Accrual(C_Payment_ID);
										} 
										catch (Exception e) {
										// TODO: handle exception
										}
									}
									else {
										
										reverseentryItem.removeAllItems();
										KeyNamePair[] shiftPair2 = null ;
										ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
										list2.add (new KeyNamePair(-1, "-Select-"));
										list2.add(new KeyNamePair(1, "Reverse Correct"));//Own Vehicle"));
										list2.add(new KeyNamePair(2, "Reverse Accrual"));
										KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
								        list2.toArray(retValue2);
								        shiftPair2=retValue2;

										for (int i = 0; i < shiftPair2.length; i++)
										{
											reverseentryItem.appendItem(shiftPair2[i].getName(), shiftPair2[i]);
										}										
									}
							}
						});
					} catch (Exception e1) {
						// TODO: handle exception
					}					
				}
			}
			reverseno=0;
		}
		else if(m_voidbtnList.contains(source)) {
			
			
			int loc = m_voidbtnList.indexOf(source);
			int C_Payment_ID=(Integer)allpayList.get(loc);

			Checkbox cb = (Checkbox)m_selectionList.get(loc);
			if(cb.isSelected()==false) {
				FDialog.error(m_WindowNo, form, "Error", "Select Record to void .");
				confirmPanel.setEnabled("Ok", true);
				return;
			}
			MPayment pay=new MPayment(Env.getCtx(), C_Payment_ID, get_TrxName());
		
			try {
				FDialog.ask(m_WindowNo, form,"Void Confirmation", "Do you want to Void Payment- "+pay.getDocumentNo()+"?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									VoidPayment(C_Payment_ID);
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
		//end
		else if (e instanceof UploadEvent) 
		{
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());
			
		}
		//end
		else if(source==bpgField) {
			
			ListItem listItembankAcc = bpgField.getSelectedItem();
			Object bankAccFieldvalue =null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			C_BP_Group_ID=0;

			if (listItembankAcc != null)
			{
				bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
				bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
				C_BP_Group_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
			}
			addPayment();
			 
			 allpayList=getAllpayList();
			 for(int i=0;i<allpayList.size();i++){
				int C_Payment_ID=(Integer)allpayList.get(i);
		        addPaymentINFO(C_Payment_ID,i);					
			 }	
			 TotalField.setValue(df.format(totalAmt));
		}
		else if (source==regionListField) {
			
			ListItem listItemregion = regionListField.getSelectedItem();
			Object regionFieldvalue =null;
			KeyNamePair regionFieldvalueKeyNamePair = null;
			region_ID=0;
			String vehicleName="";

			if (listItemregion != null)
			{
				regionFieldvalueKeyNamePair = (KeyNamePair)listItemregion.getValue();
				regionFieldvalue= regionFieldvalueKeyNamePair.getKey();
				region_ID=Integer.valueOf( regionFieldvalue+"").intValue();

			}
			addPayment();
			 
			 allpayList=getAllpayList();
			 for(int i=0;i<allpayList.size();i++){
				int C_Payment_ID=(Integer)allpayList.get(i);
		        addPaymentINFO(C_Payment_ID,i);					
			 }
			 TotalField.setValue(df.format(totalAmt));
		}
		
		else if (source==createdQTo) {
			
			addPayment();
			 
			 allpayList=getAllpayList();
			 for(int i=0;i<allpayList.size();i++){
				int C_Payment_ID=(Integer)allpayList.get(i);
		        addPaymentINFO(C_Payment_ID,i);					
			 }
			 TotalField.setValue(df.format(totalAmt));
		}
		else if (source==createdQFrom) {
			
			addPayment();
			 
			 allpayList=getAllpayList();
			 for(int i=0;i<allpayList.size();i++){
				int C_Payment_ID=(Integer)allpayList.get(i);
		        addPaymentINFO(C_Payment_ID,i);					
			 }
			 TotalField.setValue(df.format(totalAmt));
		}
		else if (source instanceof Label)
		{
			for (int i = 0; i < allpayList.size(); i++)
			{
				
				int C_Payment_ID=(Integer)allpayList.get(i);
				Label ordrLabel=(Label)paymentLabelList.get(i);

				if (source == ordrLabel)
				{
					if(!isSelectionSelected(m_selectionList.get(i))){
			        	FDialog.error(m_WindowNo, form, "FillMandatory", " Payment Not Selected ");
						return;
					}
					if(C_Payment_ID > 0){
						Vector lineMap=new Vector();
						if(hm.containsKey(C_Payment_ID))
							lineMap=(Vector)hm.get(C_Payment_ID);
						
						WCustomerPaymentInfo ss=new WCustomerPaymentInfo(m_WindowNo,C_Payment_ID,lineMap);
						ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

							@Override
							public void onEvent(Event event) throws Exception {
								
								if(ss.getList() != null && ss.getList().size() > 0)
									hm.put(C_Payment_ID,ss.getList());
							
								System.out.println(hm);
								//ordrLabel.setStyle(: # );
								if(hm.containsKey(C_Payment_ID))
									ordrLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color: #229954 ");
								
								/*
								addPayment();
								 
								 allpayList=getAllpayList();
								 for(int i=0;i<allpayList.size();i++){
									int C_Payment_ID=(Integer)allpayList.get(i);
							        addPaymentINFO(C_Payment_ID,i);					
								 }
								 TotalField.setValue(df.format(totalAmt));
								 
								 */
							}
						});						
					}					
				}				
			}			
		}
		else if(source==instrumentField) {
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
		}
		else if(source == bankField) {
			ListItem listItembankAcc = bankField.getSelectedItem();
			Object bankAccFieldvalue =null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			C_bank_ID=0;

			if (listItembankAcc != null)
			{
				bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
				bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
				C_bank_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
			}
			
		}
		
		/*else if(source == instrumentField) {
			ListItem listItembankAcc = instrumentField.getSelectedItem();
			Object bankAccFieldvalue =null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			tenderno=0;

			if (listItembankAcc != null)
			{
				bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
				bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
				tenderno=Integer.valueOf( bankAccFieldvalue+"").intValue();
			}
			
		}*/
		else if (source == branchField){

			/*ListItem listItembankAcc = branchField.getSelectedItem();
			Object bankAccFieldvalue =null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			T_BankBranch_ID=0;

			if (listItembankAcc != null)
			{
				bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
				bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
				T_BankBranch_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
			}*/
			
				
		}	
		else if (source == DocField){

			/*ListItem listItemDoc = DocField.getSelectedItem();
			Object DocFieldvalue =null;
			KeyNamePair DocFieldvalueKeyNamePair = null;
			C_DocType_ID=0;

			if (listItemDoc != null)
			{
				DocFieldvalueKeyNamePair = (KeyNamePair)listItemDoc.getValue();
				DocFieldvalue= DocFieldvalueKeyNamePair.getKey();
				C_DocType_ID=Integer.valueOf( DocFieldvalue+"").intValue();
			}*/
				
		}
		else if(source == billNoField){
			invField.setFocus(true);
		}

		else if (source == invField)
		{
			
		}	
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton

		
		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			payment_isCheck();
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
			
	}
	String contractNo="";
	String docstatus="";
	int c_bpartner_ID=0;
	Date datestart=null;
	Date datefinish=null;
	int c_Order_ID=0;
	String approved="";

	//	actionPerformed

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	
	private void payment_isCheck(){
		try{
				
			
			if(hm.size()<=0 ) {
				FDialog.error(m_WindowNo, form, "Error", "No record found.");
				return;
				
			}
			C_Bank_Account_ID=0;
			invPayamt =Env.ZERO;
			C_bank_ID=0;
			
			boolean isselection= false;
			for(int i=0;i<m_selectionList.size() ;i++) {
				
				if(isSelectionSelected(m_selectionList.get(i))) {
					isselection= true;
					
					int C_Payment_ID = (Integer) allpayList.get(i);
					MPayment pay=new MPayment(Env.getCtx(), C_Payment_ID, get_TrxName());
					if(hm.containsKey(C_Payment_ID)) {
						Vector info = (Vector)hm.get(C_Payment_ID);
						
						if(AD_Org_ID <= 0){
							FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Organization.");
							return;
						}
						
						int C_BPartner_ID =(Integer) info.get(0);
						Timestamp DateAcct = (Timestamp)info.get(1);
						//C_Bank_Account_ID=(Integer) info.get(2);
						if(hm_bankAcct.containsKey(C_Payment_ID))
							C_Bank_Account_ID =(Integer)hm_bankAcct.get(C_Payment_ID);
						else
							C_Bank_Account_ID=(Integer) info.get(2);
						String desc = (String) info.get(3);
						invPayamt =(BigDecimal)  info.get(4);
						String tendertype= (String) info.get(5);
						String refno =  (String) info.get(6);
						C_bank_ID= (Integer) info.get(7);
						String branch =(String) info.get(8);
						Timestamp instruDate = (Timestamp)info.get(9);
						
						
						
						if(C_Bank_Account_ID <= 0){
							FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Bank Account for Payment: "+pay.getDocumentNo());
							return;
						}
						if(C_BPartner_ID<=0) {
							FDialog.error(m_WindowNo, form, "FillMandatory", "Select business partner Payment: "+pay.getDocumentNo());
							return;
							
						}
						
						//if(T_BankBranch_ID == 0){
						
						if(branch !=null && !branch.isEmpty() && !branch.isBlank()) {
							
						}else {
							//FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Branch Payment: "+pay.getDocumentNo());
							//return;
						}
						
						if(C_DocType_ID <= 0){
							//FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Document Type.");
							//return;
						}
						
						
						/*
						if(billNoField == null || billNoField.getValue().equals("")){
							FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Scroll No.");
							return;
						}
						*/
						
						if(C_bank_ID <=0) {
							//FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Bank Payment: "+pay.getDocumentNo());
							//return;
							
						}
						
						if(DateAcct ==null) {
							
							FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Payment date for Payment "+pay.getDocumentNo());
							return;
						}

						String isPeriodOpen1= isPeriodOpen(DateAcct);
						if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
						{
							isPeriodOpen1="Period for Payment Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
							FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1+"\n"+ "for Payment "+pay.getDocumentNo());
							return ;
						}
						
						
						if( invPayamt.compareTo(Env.ZERO) <= 0){
								FDialog.error(m_WindowNo, form, "FillMandatory", "Payment amount must be greater than zero for Payment "+pay.getDocumentNo());
								return;
							
						}
						
						
						
					}
					/*
					//==============
					else {
						int C_BPartner_ID =pay.getC_BPartner_ID();
						Timestamp DateAcct = pay.getDateAcct();
						C_Bank_Account_ID=pay.getC_BankAccount_ID();
						String desc = pay.getDescription();
						invPayamt =pay.getPayAmt();
						String tendertype= pay.getTenderType();
						String refno =  pay.getReferenceNo();
						C_bank_ID= pay.getC_Bank_ID();
						String branch =pay.getBranch();
						Timestamp instruDate = pay.getInstrumentDate();
						
						
						
						if(C_Bank_Account_ID <= 0){
							FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Bank Account for Payment: "+pay.getDocumentNo());
							return;
						}
						if(C_BPartner_ID<=0) {
							FDialog.error(m_WindowNo, form, "FillMandatory", "Select business partner Payment: "+pay.getDocumentNo());
							return;
							
						}
						
						//if(T_BankBranch_ID == 0){
						
						if(branch !=null && !branch.isEmpty() && !branch.isBlank()) {
							
						}else {
							FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Branch Payment: "+pay.getDocumentNo());
							return;
						}
						
						if(C_DocType_ID <= 0){
							//FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Document Type.");
							//return;
						}
						
						
						
						if(C_bank_ID <=0) {
							FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Bank Payment: "+pay.getDocumentNo());
							return;
							
						}
						
						if(DateAcct ==null) {
							
							FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Payment date for Payment "+pay.getDocumentNo());
							return;
						}

						String isPeriodOpen1= isPeriodOpen(DateAcct);
						if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
						{
							isPeriodOpen1="Period for Payment Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
							FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1+"\n"+ "for Payment "+pay.getDocumentNo());
							return ;
						}
						
						
						if( invPayamt.compareTo(Env.ZERO) <= 0){
								FDialog.error(m_WindowNo, form, "FillMandatory", "Payment amount must be greater than zero for Payment "+pay.getDocumentNo());
								return;
							
						}
						
						
					}
					*/
				}
				
			}
			
			if(!isselection) {
				FDialog.error(m_WindowNo, form, "Error", "No record Selected.");
				return;
			}
			
			
			try {
				FDialog.ask(m_WindowNo, form,"Save Confirmation", "Do you want to Save Payment?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									payment_Save();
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
		
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
		
	}

	int paymentId=0;
	int print_ID=0;
	private void payment_Save()
	{
		try
		{
			
			
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			
			//boolean is_selected=false;
			MDocType doc=new MDocType(Env.getCtx(),C_DocType_ID,null);

			Savepoint sp1=null;
			Boolean isCommit=true;
			info="";
	      	trx=null;
	      	trx = Trx.get(Trx.createTrxName(trxName), true);
	      ///	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
	      ///	trx.getConnection().setAutoCommit(false);
	      	sp1=trx.setSavepoint("sp1");
	      	set_TrxName(trx.getTrxName());
	      	
			String paymentDocNo_str_All=""; 
			String paymentID_str_All=""; 
			boolean isHeaderSave=false;
			MAllocationHdr alloc=null;

	      	if(trx.isActive())
		    {
				try
				{
					
					
					boolean IsReceipt = true;
					C_Bank_Account_ID=0;
					invPayamt =Env.ZERO;
					C_bank_ID=0;
					for(int i=0;i<m_selectionList.size() ;i++) {
						
						if(isSelectionSelected(m_selectionList.get(i))) {
							
							int C_Payment_ID = (Integer) allpayList.get(i);
							MPaymentExt pay=new MPaymentExt(Env.getCtx(), C_Payment_ID, get_TrxName());
							if(hm.containsKey(C_Payment_ID)) {
								Vector info2 = (Vector)hm.get(C_Payment_ID);
								
								if(AD_Org_ID <= 0){
									FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Organization.");
									return;
								}
								
								int C_BPartner_ID =(Integer) info2.get(0);
								Timestamp DateAcct = (Timestamp)info2.get(1);
								
								if(hm_bankAcct.containsKey(C_Payment_ID))
									C_Bank_Account_ID =(Integer)hm_bankAcct.get(C_Payment_ID);
								else
									C_Bank_Account_ID=(Integer) info2.get(2);
								String desc = (String) info2.get(3);
								invPayamt =(BigDecimal)  info2.get(4);
								String tendertype= (String) info2.get(5);
								String ReferenceNo =  (String) info2.get(6);
								C_bank_ID= (Integer) info2.get(7);
								String branch =(String) info2.get(8);
								Timestamp instruDate = (Timestamp)info2.get(9);
								int chequebook_ID = 0;
								//if(info2.size() >10 )
								//	chequebook_ID = (Integer) info2.get(10);
								
								pay.setAD_Org_ID(AD_Org_ID);	
								pay.setIsReceipt(IsReceipt);
								pay.setC_BPartner_ID(C_BPartner_ID);
								pay.setDocStatus(pay.DOCSTATUS_Drafted);
								pay.setDocAction(pay.DOCACTION_Complete);
								pay.setDateAcct(DateAcct);
								pay.setDateTrx(DateAcct);
								if(C_Activity_ID > 0)
									pay.setC_Activity_ID(C_Activity_ID); 
								pay.setC_BankAccount_ID(C_Bank_Account_ID);
								//pay.setAD_OrgTrx_ID(AD_TrxOrg_ID); 
								pay.setDescription(desc);
								pay.setC_Currency_ID(322); //BDT
								pay.setPayAmt(invPayamt);
								pay.setTenderType(tendertype);//TenderType);
								pay.setReferenceNo(ReferenceNo);
								pay.setC_Bank_ID(C_bank_ID);
								pay.setBranch(branch);
								pay.setInstrumentDate(instruDate);
								
							/*	if(pay.getT_ChequeBookPages_ID() != chequebook_ID ) {
									
									X_T_ChequeBookPages prevcbp = new X_T_ChequeBookPages(Env.getCtx(), pay.getT_ChequeBookPages_ID(), get_TrxName());
									prevcbp.setIsPaid(false);
									if(!prevcbp.save()) 
									{
										isCommit=false;
										info=info+"\n<font color=red size=3>Error : "
												+ "Payment["+pay.getDocumentNo()+"] not update.<font>"
												+" Cheque No not updated " ;
									
									}	
									
									if(isCommit) {
										X_T_ChequeBookPages cbp = new X_T_ChequeBookPages(Env.getCtx(), chequebook_ID, get_TrxName());
										pay.setChequeNo(cbp.getName());
										pay.setT_ChequeBookPages_ID(chequebook_ID);
									
										cbp.setIsPaid(true);
										if(!cbp.save()) 
										{
											isCommit=false;
											info=info+"\n<font color=red size=3>Error : "
													+ "Payment["+pay.getDocumentNo()+"] not update.<font>"
													+" Cheque No not updated " ;
										
										}
									}									
								}
								*/
								
								if(isCommit) {
								
									boolean isSaveSO=pay.save();
									paymentId=pay.get_ID();
									
									if(!isSaveSO)
									{
										isCommit=false;
										info=info+"\n<font color=red size=3>Error : Payment["+pay.getDocumentNo()+"] not update.<font>"+pay.getProcessMsg();
									}
									else
									{
										String sms="";
										paymentId=pay.get_ID();
										if(paymentID_str_All.equals("")){
											paymentID_str_All=""+paymentId;
										}
										else{
											paymentID_str_All=paymentID_str_All+","+paymentId;
										}
										
										if(info2.size() > 10) {
											ArrayList allocationLineList = (ArrayList) info2.get(10);
											for (int j= 0; j < allocationLineList.size(); j++) {
												Vector alocline = (Vector) allocationLineList.get(j);
	
												int allocline_ID = (Integer) alocline.get(1);
												int C_Invoice_ID = (Integer) alocline.get(2);
												WNumberEditor actualPayAmtField = (WNumberEditor) alocline.get(3);
												WNumberEditor writeoffamtField = (WNumberEditor) alocline.get(4);
												WNumberEditor overunderamtField = (WNumberEditor) alocline.get(5);
	
												BigDecimal amt = (BigDecimal) actualPayAmtField.getValue();
												BigDecimal overUnderPayAmt = (BigDecimal) overunderamtField.getValue();
	
												MAllocationLine aLine = new MAllocationLine(Env.getCtx(), allocline_ID, get_TrxName());
												aLine.setAmount(amt);
												aLine.setOverUnderAmt(overUnderPayAmt);
	
												if (!aLine.save()) {
													isCommit = false;
													info = info + "\n<font color=red size=3>Error : AllocationLine not updated.<font>";
												}
											}
										}
									}
								}								
							}
							/*
							//==============not edited
							else {
								int C_BPartner_ID =pay.getC_BPartner_ID();
								Timestamp DateAcct = pay.getDateAcct();
								C_Bank_Account_ID=pay.getC_BankAccount_ID();
								String desc = pay.getDescription();
								invPayamt =pay.getPayAmt();
								String tendertype= pay.getTenderType();
								String ReferenceNo =  pay.getReferenceNo();
								C_bank_ID= pay.getC_Bank_ID();
								String branch =pay.getBranch();
								Timestamp instruDate = pay.getInstrumentDate();
								
								
								pay.setAD_Org_ID(AD_Org_ID);	
								pay.setIsReceipt(IsReceipt);
								pay.setC_BPartner_ID(C_BPartner_ID);
								pay.setDocStatus(pay.DOCSTATUS_Drafted);
								pay.setDocAction(pay.DOCACTION_Complete);
								pay.setDateAcct(DateAcct);
								pay.setDateTrx(DateAcct);
								if(C_Activity_ID > 0)
									pay.setC_Activity_ID(C_Activity_ID); 
								pay.setC_BankAccount_ID(C_Bank_Account_ID);
								//pay.setAD_OrgTrx_ID(AD_TrxOrg_ID); 
								pay.setDescription(desc);
								pay.setC_Currency_ID(322); //BDT
								pay.setPayAmt(invPayamt);
								pay.setTenderType(tendertype);//TenderType);
								pay.setReferenceNo(ReferenceNo);
								pay.setC_Bank_ID(C_bank_ID);
								pay.setBranch(branch);
								pay.setInstrumentDate(instruDate);
								
								boolean isSaveSO=pay.save();
								paymentId=pay.get_ID();
								
								if(!isSaveSO)
								{
									isCommit=false;
									info=info+"\n<font color=red size=3>Error : Payment["+pay.getDocumentNo()+"] not update.<font>"+pay.getProcessMsg();
								}
								else
								{
									String sms="";
									paymentId=pay.get_ID();
									if(paymentID_str_All.equals("")){
										paymentID_str_All=""+paymentId;
									}
									else{
										paymentID_str_All=paymentID_str_All+","+paymentId;
									}
									
								}
								
								
							}
							//end
							*/
														
							
							boolean isProcessed=false;
							if(isCommit !=false){
								//isProcessed=pay.processIt(pay.DOCACTION_Complete);
								isProcessed=pay.processIt(pay.DOCACTION_Prepare);

								if(isProcessed && isCommit !=false)
								{
									//pay.setDocStatus("CO");
									boolean isInvSave=pay.save();
									if(!isInvSave)
									{
										isCommit=false;
										info=info+"\n<font color=red size=3>Error : Payment  Not Saved.\n";
									}
								}
								else{
									isCommit=false;
									info=info+"\n<font color=red size=3>Error : Payment :"+pay.getDocumentNo()+" Not Completed.\n";
								}
								
							}
							
							
						}
						
					}
					
					
					if(isCommit!=false){
						///trx.getConnection().commit();
						trx.commit();
						info=info+" Payment Document No : "+paymentDocNo_str_All;
						info="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
						//SessionManager.getAppDesktop().closeActiveWindow();					
						FDialog.info(m_WindowNo, form,"Payment  saved Successfully.");
						clearAll();

					}
					else{
						FDialog.info(m_WindowNo, form, "Payment not saved.Please try Again. <br>"+info);
						if(sp1 !=null)
						{
							try
							{
								///trx.getConnection().rollback(sp1);
								trx.rollback(sp1);
							}
							catch(Exception e1)
							{
								//System.out.println("Excep111"+e1.getMessage());
							}
						}
					}
						
			}
			catch(Exception ex)
			{
				isSave=false;
				if(sp1 !=null)
				{
					try
					{
						///trx.getConnection().rollback(sp1);
						trx.rollback(sp1);
					}
					catch(Exception e1)
					{
						//System.out.println("Excep111"+e1.getMessage());
					}
					FDialog.info(m_WindowNo, form, "Payment not saved.Please try Again.");
				}
			}
			//isSave=true;
			finally{
				if(trx != null){
					  trx.close();
					  trx = null;
				}
				
			 }
		    }
			else { // Transaction is not active
				FDialog.info(m_WindowNo, form, "<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>");
			}	
	
		
		}
		catch (Exception e1) 
		{
			e1.printStackTrace();
			FDialog.info(m_WindowNo, form, "Payment not saved.Please try Again.");
		}
		finally{
				if(trx != null){
					trx.close();
					trx = null;
				}
		   }		
	}
	
	private void clearAll(){
		
		m_selectionList.clear();
		hm.clear();
		hm_bankAcct.clear();
		//allSelectField.setSelected(false);
		//m_C_BPartner_ID=0;
		addPayment();
		
		allpayList=getAllpayList();
		for(int i=0;i<allpayList.size();i++){
			int C_Payment_ID=(Integer)allpayList.get(i);
			addPaymentINFO(C_Payment_ID,i);					
		}
		TotalField.setValue(df.format(totalAmt));
		
		/*
		invField.setValue(null);
		invField.setValue("");
		salesRepField.setValue("");
		C_Invoice_ID=0;
		invPayamt = Env.ZERO;
		invTotalField.setValue("");
		unpaid_invTotalField.setValue("");
		m_selectionList.clear();
		//billNoField.setValue("");
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		
		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		hm.clear();
		actualPayAmtField.setValue(null);
		payAmtField.setValue(Env.ZERO);
		invField.setFocus(true);

		//invPayAmtField.setValue(Env.ZERO);
		//invField.getComponent().getTextbox().setFocus(true);
		/*bankAccField.clearSelection();
		DocField.clearSelection();
		C_Bank_Account_ID=0;
		C_DocType_ID=0;*/
	}
	
	private void cmd_selection (Object source)
	{
		if(source == allSelectField){
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				Checkbox cb=(Checkbox)m_selectionList.get(i);
				cb.setSelected(isSelectionSelected(allSelectField));
				
				Listbox bankacctfield = (Listbox) m_bankAcctList.get(i);
				bankacctfield.setEnabled(isSelectionSelected(allSelectField));
				
				Button voidbtn = (Button) m_voidbtnList.get(i);
				Listbox reversefield = (Listbox) reversebtnList.get(i);				
				voidbtn.setEnabled(isSelectionSelected(source));					
				reversefield.setEnabled(isSelectionSelected(source));
				Button printbtn= (Button)m_printbtnList.get(i);
				printbtn.setEnabled(isSelectionSelected(source));
			}
		}
		else{
			
		}
		
		if(m_selectionList.contains(source)) {
			
			//if(isSelectionSelected(source)) {
				int loc = m_selectionList.indexOf(source);
				Listbox bankacctfield = (Listbox) m_bankAcctList.get(loc);
				
				bankacctfield.setEnabled(isSelectionSelected(source));
				
				Button voidbtn = (Button) m_voidbtnList.get(loc);
				Listbox reversefield = (Listbox) reversebtnList.get(loc);				
				voidbtn.setEnabled(isSelectionSelected(source));					
				reversefield.setEnabled(isSelectionSelected(source));
				Button printbtn= (Button)m_printbtnList.get(loc);
				printbtn.setEnabled(isSelectionSelected(source));
			//}
			
		}
		
		/*for (int i = 0; i < m_selectionList.size(); i++)
		{
			Checkbox cb=(Checkbox)m_selectionList.get(i);
			cb.setSelected(isSelectionSelected(allSelectField));
		}*/
	}	//	cmd_selection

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
	}
	
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 
	 */
	
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();		
		
		if(((String)name).equals("AD_Org_ID"))
		{
			if(value !="")
			{	
				AD_Org_ID=Integer.parseInt((""+value));
				
				addPayment();
				 
				 allpayList=getAllpayList();
				 for(int i=0;i<allpayList.size();i++){
					int C_Payment_ID=(Integer)allpayList.get(i);
			        addPaymentINFO(C_Payment_ID,i);					
				 }
				 TotalField.setValue(df.format(totalAmt));
			}
			else
			{
				AD_Org_ID=0;
			}
			
		}

		
		else if (name.equals("C_BPartner_ID"))
		{
			if(value !=null)
			{
				bpartnerField.setValue(value);
				m_C_BPartner_ID = ((Integer)value).intValue();
			}else {
				
				bpartnerField.setValue(value);
				m_C_BPartner_ID =0;
			}
			addPayment();
			 
			 allpayList=getAllpayList();
			 for(int i=0;i<allpayList.size();i++){
				int C_Payment_ID=(Integer)allpayList.get(i);
		        addPaymentINFO(C_Payment_ID,i);					
			 }
			 TotalField.setValue(df.format(totalAmt));
		}

		else if (name.equals("C_Invoice_ID"))
		{
			
		}
		else if (name.equals("invPayAmtField")){
			if(value !=null)
			{
				invPayAmtField.setValue(value);
				invPayamt = (BigDecimal)value;
				
				if(invPayamt.compareTo(Env.ZERO) <= 0){
					FDialog.error(m_WindowNo, "Amount can not be less than or equal to Zero.");
					return;
				}
				
				if(AD_Org_ID <= 0){
					FDialog.error(m_WindowNo, "Please Select Organization.");
					return;
				}
			}
		}
		else if (name.equals("actualPayAmtField")){
			
		}
		else if (name.equals("paidAmt")){
			
		}
		else if (name.equals("writeOffAmt")){
			
		}
		
	}   //  vetoableChange
	
		
	/**************************************************************************
	 *  Lock User Interface.
	 *  Called from the Worker before processing
	 *  @param pi process info
	 */
	public void lockUI ()
	{
		Clients.showBusy("Processing...");
	}   //  lockUI

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		Clients.showBusy(null);
	}   //  unlockUI

	
	/**
	 *  Check if the accounting period is opened/closed
	 *  
	 */
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ARReceipt))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}
	private boolean isIntegerValue(BigDecimal bd) {
	    boolean ret;

	    try 
	    {
	        bd.toBigIntegerExact();
	        ret = true;
	    } 
	    catch (ArithmeticException ex) 
	    {
	        ret = false;
	    }
	    return ret;
	}
	
	  /*
	 * @date 17 June 09
	 */
	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	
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
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
	
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	} 
	
	//==for attachement
	private void processUploadMedia(Media media) {
		String fileName = media.getName();
		log.config(fileName);
		m_attachment = new MAttachment (Env.getCtx(), 335, 0, null);
		m_attachment.addEntry(fileName, getMediaData(media));
		bFile.setLabel(media.getName());
	}
	private byte[] getMediaData(Media media)  {
		byte[] bytes = null;
		
		try{
			
	      if (media.inMemory())
		     	bytes = media.isBinary() ? media.getByteData() : media.getStringData().getBytes(getCharset(media.getContentType()));
		  else {
			 InputStream is = media.getStreamData();
			 ByteArrayOutputStream baos = new ByteArrayOutputStream();
			 byte[] buf = new byte[ 1000 ];
			 int byteread = 0;
			 
				  while (( byteread=is.read(buf) )!=-1)
					baos.write(buf,0,byteread);
			
			bytes = baos.toByteArray();
		 }
		} catch (IOException e) {
			log.log(Level.SEVERE, e.getLocalizedMessage(), e);
			throw new IllegalStateException(e.getLocalizedMessage());
		}

		return bytes;
	}
	static private String getCharset(String contentType) {
		if (contentType != null) {
			int j = contentType.indexOf("charset=");
			if (j >= 0) {
				String cs = contentType.substring(j + 8).trim();
				if (cs.length() > 0) return cs;
			}
		}
		return "UTF-8";
	}
	
	private KeyNamePair[] getregion()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
        int AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());

		String sql = ""
				+" Select C_SalesRegion_ID,name from "
				+" C_SalesRegion  "
				+" WHERE isActive='Y' and AD_Client_ID="+AD_Client_ID+" "
						+ " and levelno = 4  "//AND AD_Org_ID = " +AD_Org_ID 
				+" order by name" ;
		return DB.getKeyNamePairs(sql, true);	
		
	}
	private String getStringtender(String tendertype)
	{
		String tenderName="";
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select ls.name "
				+ " from AD_Ref_List ls "
				+ "join AD_Reference ref on(ref.AD_Reference_ID=ls.AD_Reference_ID) "
				+"  where  ls.AD_Reference_ID=214 and ls.isactive ='Y' "
				+ " and ls.value= '"+tendertype+"' ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if(rs.next()){
				
				tenderName=rs.getString(1);	
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		return tenderName;
	}
	private String AreaCustomerQuery() {
		
		Timestamp now = new Timestamp(System.currentTimeMillis());
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String text = dateFormat.format(now);
      //  MUser user = new MUser(Env.getCtx(),loginUser_ID, null );
      //  int c_bpartner_ID = user.getC_BPartner_ID();
        
		String sql= " (select customer_id From " + 
				" " + 
				"(Select distinct cs.C_BPartner_ID as terrBP_ID,rg.name as terrName,rg.value as terrCode,bp.value||'-'||bp.name as terrOfficer,srgm.C_SalesRegion_Parent_ID,rg.C_SalesRegion_ID,bp.value as terrEmpID " + 
				" " + 
				"from    C_SalesRegion rg " + 
				"	left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"+text+"' " + 
				"	) and (cs.datefinish is null or cs.datefinish >= '"+text+"')) " + 
				"	left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) " + 
				"	left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"+text+"' " + 
				"	)) " + 
				"	left join C_SalesRegion prg on (prg.C_SalesRegion_ID=srgm.C_SalesRegion_Parent_ID) " + 
				"	left join T_SalesRegionMapping srgm1 on (srgm1.C_SalesRegion_ID=prg.C_SalesRegion_ID and srgm1.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=prg.C_SalesRegion_ID and datestart <= '"+text+"' " + 
				"	)) " + 
				" " + 
				"where   rg.levelno=5 "+ //and rg.AD_Org_ID="+AD_Org_ID+" " + 
				" " + 
				"order by terrName " + 
				" " + 
				") tr " + 
				" " + 
				"left join " + 
				" " + 
				"(Select distinct cs.C_BPartner_ID as areaBP_ID, rg.name as area,rg.value as areaCode,bp.value||'-'||bp.name as areaOff,srgm.C_SalesRegion_Parent_ID,rg.C_SalesRegion_ID,bp.value as areaEmpID " + 
				" " + 
				"from    C_SalesRegion rg " + 
				"	left join T_SupervisorAssignment cs on (rg.C_SalesRegion_ID=cs.C_SalesRegion_ID and cs.datestart = (Select max(datestart) from T_SupervisorAssignment where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"+text+"' " + 
				"	) and (cs.datefinish is null or cs.datefinish >= '"+text+"')) " + 
				"	left join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) " + 
				"	left join T_SalesRegionMapping srgm on (srgm.C_SalesRegion_ID=rg.C_SalesRegion_ID and srgm.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=rg.C_SalesRegion_ID and datestart <= '"+text+"' " + 
				"	)) " + 
				"	left join C_SalesRegion prg on (prg.C_SalesRegion_ID=srgm.C_SalesRegion_Parent_ID) " + 
				"	left join T_SalesRegionMapping srgm1 on (srgm1.C_SalesRegion_ID=prg.C_SalesRegion_ID and srgm1.datestart=(Select max(datestart) from T_SalesRegionMapping where C_SalesRegion_ID=prg.C_SalesRegion_ID and datestart <= '"+text+"' " + 
				"	)) " + 
				" " + 
				"where   rg.levelno=4 "+//and rg.AD_Org_ID="+AD_Org_ID+" " + 
				" " + 
				"order by area " + 
				" " + 
				")ar on (tr.C_SalesRegion_Parent_ID=ar.C_SalesRegion_ID) " + 
				" " + 				
				"left join  " + 
				"( " + 
				"Select  territory_ID,bp.value as cus_val,bp.name as customer,cs.datefinish as enddate,bp.C_BPartner_ID as customer_id " + 
				" " + 
				"from    T_CustomerAssignment cs  " + 
				"	join C_BPartner bp on (bp.C_BPartner_ID=cs.C_BPartner_ID) " + 
				" " + 
				"where    datestart <=  '"+text+"' " + 
				"	 and cs.datestart = (Select max(datestart) from T_CustomerAssignment where C_Bpartner_ID=bp.c_bpartner_id and datestart <= '"+text+"')	 " + 
				"	and (cs.datefinish is null or cs.datefinish >= '"+text+"') " + 
				" " + 
				"order by territory_ID " + 
				") customer on (customer.territory_ID = tr.C_SalesRegion_ID) " + 
				" " + 
				" where ar.C_SalesRegion_ID in ( " + region_ID+")"+
				" " + 
				"  )";
		
		return sql;
		
		
	}
	
	private int getAPDocType()
	{
		C_DocType_ID=0;
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType "
				+ " where docbasetype in ('APP') and ad_client_id="+AD_Client_ID //ARR
				+ " order by name ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if(rs.next()){
				
				C_DocType_ID= rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		return C_DocType_ID;
	}
	private int getARDocType()
	{
		C_DocType_ID=0;
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType "
				+ " where docbasetype in ('ARR') and ad_client_id="+AD_Client_ID //ARR
				+ " order by name ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if(rs.next()){
				
				C_DocType_ID= rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		return C_DocType_ID;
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
		
	private void printPayment(int C_Doctype_ID, int doc_ID, String documentno ){

		try
		{
			//printReport(doc_ID,"Money Receipt");
			printReport(doc_ID,"Receive/Payment Voucher");
			
		}
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
	

	}
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printReport(int  M_Movement_ID, String reportname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='"+reportname+"'";;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}
		//System.out.println("test: ID: printed "+m_Name);
		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(),instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocNO");
			//para.setP_Number(new BigDecimal(T_ProductionOrder_Trx_ID));
			//para.setP_String(documentno);
			//para.setInfo(documentno);
			//para.setP_String(documentno);
			//para.setInfo(M_Movement_ID);
			
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setRecord_ID(M_Movement_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,
				"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();
		//System.out.println("test: ID: printed ");
		return true;
	} // init
	
	private void VoidPayment(int C_Payment_ID){

		try
		{
			
			boolean isCommit=true;
			//===============================Save=============================
			//Savepoint sp1=null;
			
			boolean isProcessed=false;
			
			try{
				trx = null;
				trx = Trx.get(Trx.createTrxName("Voidpayment"), true);		      	
		      	trx.start();			
				
		      	if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
		      	}
		      	else { // Transaction is not active
		      		info=info+ "<font color=red>Error :Transaction: "
							+ get_TrxName()
							+ " is unable to Active.Please try again after 5 Minutes.</font>";
					if (trx != null){
						trx.close();
						set_TrxName(null);
					}
					FDialog.info(m_WindowNo, form, info+"<br>"+"Payment Not Save");
					return;
				}
				if(trx.isActive())
			     {	
					if(isCommit){
						MPayment payment=new MPayment(Env.getCtx(), C_Payment_ID, get_TrxName());
						boolean isprocessed = payment.processIt(MPayment.DOCACTION_Void);
						if(isprocessed) {
							if(!payment.save()) {
								
								isCommit=false;
								FDialog.error(m_WindowNo, form, "Message", " Record not voided");
								return;

							}else {
								
								//========void allocation
								String sql =" select ln.c_allocationhdr_id  "
										+ "  from C_AllocationLine ln"
										+ "	join c_allocationhdr hdr on(ln.c_allocationhdr_id=hdr.c_allocationhdr_id) "
										+ "	  where hdr.docstatus in ('DR') and hdr.isactive='Y' "
										+ " and ln.C_payment_ID = "+payment.get_ID()
										+ "	fetch first row only ";
								int alloc_ID = DB.getSQLValue(get_TrxName(), sql);
								
								if(alloc_ID > 0) {
									MAllocationHdr alloc = new MAllocationHdr (Env.getCtx(),alloc_ID,get_TrxName());
									
									if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){
										
										isprocessed = alloc.processIt(MAllocationHdr.DOCACTION_Void);
										if(isprocessed){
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
								
								
								//end
							}
						}else {
							isCommit=false;
							FDialog.error(m_WindowNo, form, "Message", " Record not voided");
							return;
						}
											
					}
					if(isCommit){
						//trx.getConnection().commit();
						trx.commit();
						//FDialog.info(m_WindowNo, form, "Document Voided successfully.");
						//SessionManager.getAppDesktop().closeActiveWindow();
					}
					else
					{
						try
						{
							isCommit=false;
							//trx.getConnection().rollback(sp1);
							trx.rollback();
							System.out.println("Error");
							//isSave=false;
							FDialog.error(m_WindowNo, "Error","Document not saved when voided."+info);
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
					}
					
			     }
			  }//try
				catch (Exception e)
			   {
//						/isMovementCreated=false;
				    System.out.println("Document void run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
					//isSave=false;
					System.out.println("Excep"+e.getMessage());
					try
					{
						//trx.getConnection().rollback(sp1);
						trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					//No Production order created
					info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			   }
			   finally{
				   if(isCommit==false){
					   FDialog.error(m_WindowNo,  "Error", "Request not Save.Please try again. <br> "+info);
				   }
				   else{
					   
					  FDialog.info(m_WindowNo, form, "Document Voided successfully.");
					  addPayment();			 
					  allpayList=getAllpayList();
					  for(int i=0;i<allpayList.size();i++){
						  int Payment_ID=(Integer)allpayList.get(i);
					       addPaymentINFO(Payment_ID,i);					
					  }
					  TotalField.setValue(df.format(totalAmt));
				   }
				   if(trx != null) 
					   trx.close();
				   trx=null;
			   }
			}
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
	
		
	
	}
	
	private void Reverse_Accrual(int C_Payment_ID){

		try
		{
			
			boolean isCommit=true;
			//===============================Save=============================
			//Savepoint sp1=null;
			
			boolean isProcessed=false;
			
			try{
				trx = null;
				trx = Trx.get(Trx.createTrxName("Reversepayment"), true);		      	
		      	trx.start();			
				
		      	if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
		      	}
		      	else { // Transaction is not active
		      		info=info+ "<font color=red>Error :Transaction: "
							+ get_TrxName()
							+ " is unable to Active.Please try again after 5 Minutes.</font>";
					if (trx != null){
						trx.close();
						set_TrxName(null);
					}
					FDialog.info(m_WindowNo, form, info+"<br>"+"Payment Not Save");
					return;
				}
				if(trx.isActive())
			     {	
					if(isCommit){
						MPayment payment=new MPayment(Env.getCtx(), C_Payment_ID, get_TrxName());

						boolean isprocessed = payment.processIt(MPayment.DOCACTION_Reverse_Accrual);
						if(isprocessed) {
							if(!payment.save()) {
								
								isCommit=false;
								FDialog.error(m_WindowNo, form, "Message", " Record not Reversed");
								return;

							}
						}else {
							isCommit=false;
							FDialog.error(m_WindowNo, form, "Message", " Record not Reversed");
							return;
						}
											
					}
					if(isCommit){
						//trx.getConnection().commit();
						trx.commit();
						//FDialog.info(m_WindowNo, form, "Document Voided successfully.");
						//SessionManager.getAppDesktop().closeActiveWindow();
					}
					else
					{
						try
						{
							isCommit=false;
							//trx.getConnection().rollback(sp1);
							trx.rollback();
							System.out.println("Error");
							//isSave=false;
							FDialog.error(m_WindowNo, "Error","Document not saved when Reversed."+info);
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
					}
					
			     }
			  }//try
				catch (Exception e)
			   {
//						/isMovementCreated=false;
				    System.out.println("Document void run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
					//isSave=false;
					System.out.println("Excep"+e.getMessage());
					try
					{
						//trx.getConnection().rollback(sp1);
						trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					//No Production order created
					info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			   }
			   finally{
				   if(isCommit==false){
					   FDialog.error(m_WindowNo,  "Error", "Request not Save.Please try again. <br> "+info);
				   }
				   else{
					   
					  FDialog.info(m_WindowNo, form, "Document Reversed successfully.");
					  addPayment();			 
					  allpayList=getAllpayList();
					  for(int i=0;i<allpayList.size();i++){
						  int Payment_ID=(Integer)allpayList.get(i);
					       addPaymentINFO(Payment_ID,i);					
					  }
					  TotalField.setValue(df.format(totalAmt));
				   }
				   if(trx != null) 
					   trx.close();
				   trx=null;
			   }
			}
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}	
	}
	private void Reverse_Correct(int C_Payment_ID){

		try
		{
			
			boolean isCommit=true;
			//===============================Save=============================
			//Savepoint sp1=null;
			
			boolean isProcessed=false;
			
			try{
				trx = null;
				trx = Trx.get(Trx.createTrxName("Reversepayment"), true);		      	
		      	trx.start();			
				
		      	if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
		      	}
		      	else { // Transaction is not active
		      		info=info+ "<font color=red>Error :Transaction: "
							+ get_TrxName()
							+ " is unable to Active.Please try again after 5 Minutes.</font>";
					if (trx != null){
						trx.close();
						set_TrxName(null);
					}
					FDialog.info(m_WindowNo, form, info+"<br>"+"Payment Not Save");
					return;
				}
				if(trx.isActive())
			     {	
					if(isCommit){
						MPayment payment=new MPayment(Env.getCtx(), C_Payment_ID, get_TrxName());

						boolean isprocessed = payment.processIt(MPayment.DOCACTION_Reverse_Correct);
						if(isprocessed) {
							if(!payment.save()) {
								
								isCommit=false;
								FDialog.error(m_WindowNo, form, "Message", " Record not Reversed");
								return;

							}
						}else {
							isCommit=false;
							FDialog.error(m_WindowNo, form, "Message", " Record not Reversed");
							return;
						}
											
					}
					if(isCommit){
						//trx.getConnection().commit();
						trx.commit();
						//FDialog.info(m_WindowNo, form, "Document Voided successfully.");
						//SessionManager.getAppDesktop().closeActiveWindow();
					}
					else
					{
						try
						{
							isCommit=false;
							//trx.getConnection().rollback(sp1);
							trx.rollback();
							System.out.println("Error");
							//isSave=false;
							FDialog.error(m_WindowNo, "Error","Document not saved when Reversed."+info);
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
					}
					
			     }
			  }//try
				catch (Exception e)
			   {
//						/isMovementCreated=false;
				    System.out.println("Document void run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
					//isSave=false;
					System.out.println("Excep"+e.getMessage());
					try
					{
						//trx.getConnection().rollback(sp1);
						trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					//No Production order created
					info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			   }
			   finally{
				   if(isCommit==false){
					   FDialog.error(m_WindowNo,  "Error", "Request not Save.Please try again. <br> "+info);
				   }
				   else{
					   
					  FDialog.info(m_WindowNo, form, "Document Reversed successfully.");
					  addPayment();			 
					  allpayList=getAllpayList();
					  for(int i=0;i<allpayList.size();i++){
						  int Payment_ID=(Integer)allpayList.get(i);
					       addPaymentINFO(Payment_ID,i);					
					  }
					  TotalField.setValue(df.format(totalAmt));
				   }
				   if(trx != null) 
					   trx.close();
				   trx=null;
			   }
			}
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}	
	}

}
