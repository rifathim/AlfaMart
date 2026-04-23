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
package org.sysnova.webui.apps.form;

import static org.compiere.model.SystemIDs.COLUMN_C_INVOICE_C_BPARTNER_ID;
import static org.compiere.model.SystemIDs.COLUMN_C_INVOICE_C_CURRENCY_ID;
import static org.compiere.model.SystemIDs.COLUMN_C_PERIOD_AD_ORG_ID;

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
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.ClientInfo;
import org.adempiere.webui.LayoutUtils;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Column;
import org.adempiere.webui.component.Columns;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Datebox;
import org.adempiere.webui.component.DocumentLink;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.ListModelTable;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.ListboxFactory;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.WListbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.WTableModelEvent;
import org.adempiere.webui.event.WTableModelListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.apps.form.Allocation;
import org.compiere.minigrid.IMiniTable;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MBPartner;
import org.compiere.model.MColumn;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MRequisition;
import org.compiere.model.MRfQ;
import org.compiere.model.MRole;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.compiere.model.M_Registration;
import org.compiere.process.ProcessInfo;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.TrxRunnable;
import org.compiere.util.Util;
import org.compiere.wf.MWFActivity;
import org.compiere.wf.MWFNode;
import org.compiere.wf.MWFProcess;
import org.sysnova.model.MBillChecking;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Center;
import org.zkoss.zul.Div;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Hlayout;
import org.zkoss.zul.Html;
import org.zkoss.zul.North;
import org.zkoss.zul.South;

import static org.adempiere.webui.ClientInfo.*;

/**
 * Allocation Form
 *
 * @author  Jorg Janke
 * @version $Id: VAllocation.java,v 1.2 2006/07/30 00:51:28 jjanke Exp $
 * 
 * Contributor : Fabian Aguilar - OFBConsulting - Multiallocation
 */
public class WMultipleDocApprovalMV 
	implements IFormController, EventListener<Event>, WTableModelListener, ValueChangeListener
{

	private CustomForm form = new CustomForm();
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame frame
	 */
	public WMultipleDocApprovalMV()
	{
		Env.setContext(Env.getCtx(), form.getWindowNo(), "IsSOTrx", "Y");   //  defaults to no
		try
		{
			//super.dynInit();
			dynInit();
			zkInit();
		//	calculate();
			loadBPartner();
		}
		catch(Exception e)
		{
			//log.log(Level.SEVERE, "", e);
		}
		
		if (ClientInfo.isMobile()) 
		{
			ClientInfo.onClientInfo(form, this::onClientInfo);
		}
	}	//	init
	
	//
	private Borderlayout mainLayout = new Borderlayout();
	private Panel parameterPanel = new Panel();
	private Panel allocationPanel = new Panel(); //footer
	//private Grid parameterLayout = GridFactory.newGridLayout();
	private Grid parameterLayout = new Grid();
	private Grid wfLayout =  new Grid(); //GridFactory.newGridLayout();
	private Label bpartnerLabel = new Label();
	private WTableDirEditor bpartnerSearch = null;
	private WListbox invoiceTable = ListboxFactory.newDataTable();
	private WListbox paymentTable = ListboxFactory.newDataTable();
	private Borderlayout infoPanel = new Borderlayout();
	private Panel paymentPanel = new Panel();
	private Panel invoicePanel = new Panel();
	private Label paymentLabel = new Label();
	private Label invoiceLabel = new Label();
	private Borderlayout paymentLayout = new Borderlayout();
	//private Borderlayout invoiceLayout = new Borderlayout();
	private Label paymentInfo = new Label();
	private Label invoiceInfo = new Label();
	private Grid allocationLayout = GridFactory.newGridLayout();
	private Label differenceLabel = new Label();
	private Textbox differenceField = new Textbox();
	private Button allocateButton = new Button();
	private Button refreshButton = new Button();
	private Label currencyLabel = new Label();
	private WTableDirEditor currencyPick = null;
	private Checkbox multiCurrency = new Checkbox();
	private Label chargeLabel = new Label();
	private WTableDirEditor chargePick = null;
	private Label DocTypeLabel = new Label();
	private WTableDirEditor DocTypePick = null;
	private Label allocCurrencyLabel = new Label();
	private Hlayout statusBar = new Hlayout();
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	private Checkbox autoWriteOff = new Checkbox();
	private Label organizationLabel = new Label();
	private WTableDirEditor organizationPick;
	private int noOfColumn;
	
	//====================by ayesha
	private Label createdQLabel = new Label("Date Range");
	private Datebox createdQFrom = new Datebox();
	private Datebox createdQTo = new Datebox();	
	
	private int loginUser_ID=0;
	private int AD_Client_ID=0;
	private int AD_Org_ID=0;
	
	int C_BP_Group_ID=0;
	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();
	
	private Panel southPanel = new Panel();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true, true, false, false, false, false, false);

	private ArrayList m_printbtnList = new ArrayList();
	private ArrayList m_voidbtnList = new ArrayList();
	ArrayList reversebtnList=new ArrayList();
	private ArrayList m_paymentIDList = new ArrayList();
	HashMap hm=new HashMap();
	int m_AD_Org_ID =0;
	int m_C_BPartner_ID=0;
	
	Trx trx = null;

	private Button selectAll = new Button("Select/Deselect All");
	private Button voidbtn = new Button("Reject");
	//end
	boolean isallselected= false;
	
	private Label searchDocNoLabel = new Label("Document No");
	private Textbox searchDocNoField = new Textbox();
	
	private Label searchAmtLabel = new Label("Amount");
	private WNumberEditor searchAmtField = new WNumberEditor();
	
	//============================ Header Part Bill Submission Info============================
		private Label docTypeLabel = new Label("Document Info");
		private Label docTypeField= new Label();

		private Label docNoLabel = new Label("Document No");
		private Label docNoField= new Label();
		
		private Label lHistory = new Label("Approval History");
		private Html fHistory = new Html();
		private final static String HISTORY_DIV_START_TAG = "<div style='height: 100px; border: 1px solid #7F9DB9;'>";

		private Label answerLabel = new Label("Approve");
		private Listbox answerField= new Listbox();

		private Label msgLabel = new Label("Message");
		private Textbox msgField = new Textbox();
		
		private Label amountLabel = new Label("Amount");
		private Label amountField = new Label();
		
		private Label forwardLabel = new Label("Forward To");
		private Listbox forwardField= new Listbox();
		
		Button detailBtn=null;
		//==============by ayesha 
	Button printBtn=null;
	Button attachmentBtn=null;	
	
	Button recommendWinner=null;
	int approverCnt= 0;
	//end
	
	/**
	 *  Static Init
	 *  @throws Exception
	 */
	private void zkInit() throws Exception
	{
		//
		Div div = new Div();
		div.setStyle("height: 100%; width: 100%; overflow: auto;");
		//div.setStyle("height: 100%; width: 100%;");

		div.appendChild(mainLayout);
		form.appendChild(div);
		ZKUpdateUtil.setWidth(mainLayout, "100%");
		
		/////
		mainLayout.setStyle("min-height: 600px");
		/////
		
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		autoWriteOff.setSelected(false);
		autoWriteOff.setText(Msg.getMsg(Env.getCtx(), "AutoWriteOff", true));
		autoWriteOff.setTooltiptext(Msg.getMsg(Env.getCtx(), "AutoWriteOff", false));
		//
		parameterPanel.appendChild(parameterLayout);
		allocationPanel.appendChild(allocationLayout);
		bpartnerLabel.setText(Msg.translate(Env.getCtx(), "C_BPartner_ID"));
		//paymentLabel.setText(" " + Msg.translate(Env.getCtx(), "C_Payment_ID"));
		paymentLabel.setText(" " +"Documents waiting for approval");
		invoiceLabel.setText(" Approval Document");
		paymentPanel.appendChild(paymentLayout);
		invoicePanel.appendChild(wfLayout);
		invoiceInfo.setText(".");
		paymentInfo.setText(".");
		chargeLabel.setText(" " + Msg.translate(Env.getCtx(), "C_Charge_ID"));
		DocTypeLabel.setText(" " + Msg.translate(Env.getCtx(), "C_DocType_ID"));	
		differenceLabel.setText(Msg.getMsg(Env.getCtx(), "Difference"));
		differenceField.setText("0");
		differenceField.setReadonly(true);
		differenceField.setStyle("text-align: right");
		allocateButton.setLabel(Util.cleanAmp(Msg.getMsg(Env.getCtx(), "Process")));
		allocateButton.addActionListener(this);
		refreshButton.setLabel(Util.cleanAmp(Msg.getMsg(Env.getCtx(), "Refresh")));
		refreshButton.addActionListener(this);
		refreshButton.setAutodisable("self");
		currencyLabel.setText(Msg.translate(Env.getCtx(), "C_Currency_ID"));
		multiCurrency.setText(Msg.getMsg(Env.getCtx(), "MultiCurrency"));
		multiCurrency.addActionListener(this);
		allocCurrencyLabel.setText(".");
		
		organizationLabel.setText(Msg.translate(Env.getCtx(), "AD_Org_ID"));
		
		// parameters layout
		North north = new North();
		north.setBorder("none");
		north.setSplittable(true);
		north.setCollapsible(true);
		mainLayout.appendChild(north);
		north.appendChild(parameterPanel);
		parameterPanel.setStyle("max-height: 150px;"); // for that panel scroll working 
		north.setAutoscroll(true);
		
		layoutParameterAndSummary();
		
		// payment layout
		paymentPanel.appendChild(paymentLayout);
		ZKUpdateUtil.setWidth(paymentPanel, "100%");
		ZKUpdateUtil.setWidth(paymentLayout, "100%");
		ZKUpdateUtil.setVflex(paymentPanel, "1");
		ZKUpdateUtil.setVflex(paymentLayout, "1");
		
		
		// invoice layout
		//invoicePanel.appendChild(invoiceLayout);
		invoicePanel.appendChild(wfLayout);
		ZKUpdateUtil.setWidth(invoicePanel, "100%");
	//	ZKUpdateUtil.setWidth(invoiceLayout, "100%");
		ZKUpdateUtil.setWidth(wfLayout, "100%");
		ZKUpdateUtil.setVflex(invoicePanel, "1");
	//	ZKUpdateUtil.setVflex(invoiceLayout, "1");
		ZKUpdateUtil.setVflex(wfLayout, "1");
				
		// payment layout north - label
		north = new North();
		north.setBorder("none");
		paymentLayout.appendChild(north);
		north.appendChild(paymentLabel);
		ZKUpdateUtil.setVflex(paymentLabel, "min");
		
		/*
		// payment layout south - sum
		South south = new South();
		south.setBorder("none");
		paymentLayout.appendChild(south);
		south.appendChild(paymentInfo.rightAlign());
		ZKUpdateUtil.setVflex(paymentInfo, "min");
		*/
		
		//payment layout center - payment list
		Center center = new Center();
		paymentLayout.appendChild(center);
		center.appendChild(paymentTable);
		ZKUpdateUtil.setWidth(paymentTable, "100%");
		ZKUpdateUtil.setVflex(paymentTable, "1");
		center.setBorder("none");
		
		/*
		// invoice layout north - label
		north = new North();
		north.setBorder("none");
		wfLayout.appendChild(north);
		north.appendChild(invoiceLabel);
		ZKUpdateUtil.setVflex(invoiceLabel, "min");
		*/
		
		/*
		// invoice layout north - label
		north = new North();
		north.setBorder("none");
		invoiceLayout.appendChild(north);
		north.appendChild(invoiceLabel);
		ZKUpdateUtil.setVflex(invoiceLabel, "min");
		
		
		// invoice layout south - sum
		South south = new South();
		south.setBorder("none");
		invoiceLayout.appendChild(south);
		south.appendChild(invoiceInfo.rightAlign());
		ZKUpdateUtil.setVflex(invoiceInfo, "min");
		// invoice layout center - invoice list
		center = new Center();
		invoiceLayout.appendChild(center);
		center.appendChild(invoiceTable);
		ZKUpdateUtil.setWidth(invoiceTable, "100%");
		ZKUpdateUtil.setVflex(invoiceTable, "1");
		center.setStyle("border: none");
		*/
		
		
		
		// mainlayout center - payment + invoice 
		center = new Center();
		mainLayout.appendChild(center);
		center.appendChild(infoPanel);
		ZKUpdateUtil.setHflex(infoPanel, "1");
		ZKUpdateUtil.setVflex(infoPanel, "1");
		
		infoPanel.setStyle("border: none");
		ZKUpdateUtil.setWidth(infoPanel, "100%");
		
		
		
		// north of mainlayout center - payment
		north = new North();
		north.setBorder("none");
		infoPanel.appendChild(north);
		north.appendChild(paymentPanel);
		north.setAutoscroll(true);
		north.setSplittable(true);
		north.setSize("50%");
		north.setCollapsible(true);

		
		// center of mainlayout center - invoice
		center = new Center();
		center.setBorder("none");
		infoPanel.appendChild(center);
		center.appendChild(invoicePanel);
		//center.setSize("20%");	
		center.setAutoscroll(true);
		infoPanel.setStyle("min-height: 300px;");
		
	}   //  jbInit

	private Label totalDocLabel = new Label("Total Document ");
	private Label totalDocField = new Label();
	
	private Label searchDocTypeLabel = new Label("Document Type");
	private Listbox searchDocTypeField = new Listbox();
	
	
	protected void layoutParameterAndSummary() {
		Rows rows = null;
		Row row = null;
		
		setupParameterColumns();
		
		rows = parameterLayout.newRows();
		row = rows.newRow();
				
		row.appendCellChild(totalDocLabel,1);
		//totalDocLabel.setValue("Total Document :"+getUserActivitiesCount());
		row.appendCellChild(totalDocField,1);
		totalDocField.setValue(""+getUserActivitiesCount());
		totalDocLabel.setStyle("font-weight:bold;");
		//totalDocField.setStyle("font-weight:bold;color:blue;font-size:12px");
		//totalDocLabel.setStyle("font-weight:bold;color:blue;");
		
		organizationLabel.setStyle("font-weight: bold");
		row.appendCellChild(organizationLabel,1);
		ZKUpdateUtil.setHflex(organizationPick.getComponent(), "true");
		row.appendCellChild(organizationPick.getComponent(),2);
		organizationPick.showMenu();
		
		
		bpgLabel.setStyle("font-weight: bold");
		//row.appendCellChild(bpgLabel,1);
		bpgField.setRows(1);
		bpgField.setMold("select");
		KeyNamePair[] bpgFieldKeyNamePair = getBPGroup();

		for (int i = 0; i < bpgFieldKeyNamePair.length; i++)
		{
			bpgField.appendItem(bpgFieldKeyNamePair[i].getName(), bpgFieldKeyNamePair[i]);
		}
		//row.appendCellChild(bpgField,2);
		bpgField.setStyle("width:180px");
		bpgField.addActionListener(this);
		
		bpartnerLabel.setStyle("font-weight: bold");
		row.appendCellChild(bpartnerLabel,1);
		ZKUpdateUtil.setHflex(bpartnerSearch.getComponent(), "true");
		row.appendCellChild(bpartnerSearch.getComponent(),2);
		bpartnerSearch.showMenu();
		
		
		row.appendCellChild(searchDocTypeLabel,1);
		searchDocTypeLabel.setStyle("font-weight:bold");

		row.appendCellChild(searchDocTypeField,2);
		searchDocTypeField.setRows(1);
		searchDocTypeField.setMold("select");
		
		KeyNamePair[] searchByFieldKeyNamePair = getDocType() ;

		for (int i = 0; i < searchByFieldKeyNamePair.length; i++)
		{
			searchDocTypeField.appendItem(searchByFieldKeyNamePair[i].getName(), searchByFieldKeyNamePair[i]);
		}
		searchDocTypeField.addActionListener(this);
		
		row = rows.newRow();
		//row.appendChild(dateLabel.rightAlign());
		//row.appendChild(dateField.getComponent());
		createdQLabel.setStyle("font-weight: bold");
		row.appendCellChild(createdQLabel,1);
		Hbox hbox = new Hbox();
		hbox.appendChild(createdQFrom);
		hbox.appendChild(createdQTo);
		row.appendCellChild(hbox,2);
		createdQFrom.addEventListener(Events.ON_CHANGE, this);
		createdQTo.addEventListener(Events.ON_CHANGE, this);
		
		row.appendCellChild(searchDocNoLabel,1);
		row.appendCellChild(searchDocNoField,2);
		searchDocNoField.addEventListener(Events.ON_CHANGE, this);
		searchDocNoField.addEventListener(Events.ON_OK, this);
		searchDocNoLabel.setStyle("font-weight:bold");
		//searchDocNoField.setWidth("98%");
		
		row.appendCellChild(searchAmtLabel,1);
		row.appendCellChild(searchAmtField.getComponent(),2);
		searchAmtField.addValueChangeListener(this);
		searchAmtLabel.setStyle("font-weight:bold");
		//searchAmtLabel.setWidth("98%");
		
		
		if (noOfColumn < 6)		
			LayoutUtils.compactTo(parameterLayout, noOfColumn);
		else
			LayoutUtils.expandTo(parameterLayout, noOfColumn, true);
		
		//=============confirm 
		setupParameterColumns2();
		
		rows = wfLayout.newRows();
		Row productColRow = rows.newRow();
				
		productColRow.appendCellChild(docNoLabel,1);
		productColRow.appendCellChild(docNoField,1);
		docNoLabel.setStyle("font-weight:bold");
		docNoField.setStyle("font-weight:bold;color:blue");
		
		productColRow.appendCellChild(docTypeLabel,1);
		productColRow.appendCellChild(docTypeField,1);
		docTypeLabel.setStyle("font-weight:bold");
		
		//productColRow.appendChild(otherInfoLabel);
		//productColRow.appendChild(otherInfoField);
		//otherInfoLabel.setStyle("font-weight:bold");
		//productColRow = rows.newRow();
		
		detailBtn = new Button("Detail");
		detailBtn.setTooltiptext("This will take you to document window.");
		detailBtn.addEventListener(Events.ON_CLICK, this);
		detailBtn.setImage(ThemeManager.getThemeResource("images/Zoom16.png"));
		detailBtn.setStyle("height: 10px; width:100px;font-size:12px;font-weight:bold;color:#380000");
		productColRow.appendCellChild(detailBtn,1);
		
		//=========by ayesha
		printBtn = new Button("Print");
		printBtn.setTooltiptext("Print Document");
		printBtn.addEventListener(Events.ON_CLICK, this);
		printBtn.setImage(ThemeManager.getThemeResource("images/Print16.png"));
		printBtn.setStyle("height: 10px; width:100px;font-size:12px;font-weight:bold;color:#380000");
		productColRow.appendCellChild(printBtn,1);
		
		attachmentBtn = new Button("Attachment");
		attachmentBtn.setTooltiptext("Press For Attachment.");
		attachmentBtn.addEventListener(Events.ON_CLICK, this);
		attachmentBtn.setImage(ThemeManager.getThemeResource("images/Attachment16.png"));
		//attachmentBtn.setEnabled(false);
		attachmentBtn.setStyle("height: 7.5px; width:120px;font-size:12px;font-weight:bold;color:#380000");
		productColRow.appendCellChild(attachmentBtn,1);
		
		recommendWinner = new Button("Recommend Winner");
		//recommendWinner.setTooltiptext("Press For Attachment.");
		recommendWinner.addEventListener(Events.ON_CLICK, this);
		//recommendWinner.setImage(ThemeManager.getThemeResource("images/Attachment16.png"));
		recommendWinner.setEnabled(false);
		recommendWinner.setStyle("height: 7.5px; width:250px;font-size:12px;font-weight:bold;color:#380000");
		productColRow.appendCellChild(recommendWinner,2);
		//=========by ayesha
				
		productColRow = rows.newRow();

		productColRow.appendCellChild(lHistory,1);
		productColRow.appendCellChild(fHistory,7);
		lHistory.setStyle("font-weight:bold");
		//lHistory.setWidth("98%");
		ZKUpdateUtil.setHflex(fHistory, "true");
		fHistory.setContent (HISTORY_DIV_START_TAG+"</div>");

		productColRow = rows.newRow();
		productColRow.appendCellChild(answerLabel,1);
		answerLabel.setStyle("font-weight:bold");

		productColRow.appendCellChild(answerField,1);
		answerField.setRows(1);
		answerField.setMold("select");
		ArrayList<KeyNamePair> alist = new ArrayList<KeyNamePair>();
		alist.add (new KeyNamePair(-1, "-Select-"));
		alist.add(new KeyNamePair(1, "Yes"));
		alist.add(new KeyNamePair(2, "No"));
        KeyNamePair[] retValue = new KeyNamePair[alist.size()];
        alist.toArray(retValue);
		KeyNamePair[] answerKeyNamePair = retValue;

		for (int i = 0; i < answerKeyNamePair.length; i++)
		{
			answerField.appendItem(answerKeyNamePair[i].getName(), answerKeyNamePair[i]);
		}
		answerField.addActionListener(this);
		answerField.setWidth("98%");

		productColRow = rows.newRow();
		//productColRow = productRows.newRow();
		productColRow.appendCellChild(msgLabel,1);
		msgLabel.setStyle("font-weight:bold");
		productColRow.appendCellChild(msgField,8);
		msgField.setWidth("98%");
		msgField.setMultiline(true);
		
		//productColRow = productRows.newRow();
		productColRow.appendCellChild(forwardLabel,1);
		forwardLabel.setStyle("font-weight:bold");

		productColRow.appendCellChild(forwardField,2);
		forwardField.setRows(1);
		forwardField.setMold("select");
		forwardField.setWidth("98%");
		forwardField.addActionListener(this);
		
		if (noOfColumn < 6)		
			LayoutUtils.compactTo(wfLayout, noOfColumn);
		else
			LayoutUtils.expandTo(wfLayout, noOfColumn, true);
		
		
		southPanel.appendChild(selectAll);
		selectAll.addActionListener(this);
		//southPanel.appendChild(voidbtn);
		voidbtn.addActionListener(this);
		southPanel.appendChild(confirmPanel);
		//southPanel.appendChild(statusBar);
		South south = new South();
		south.setStyle("border: none");
		mainLayout.appendChild(south);
		south.appendChild(southPanel);
		ZKUpdateUtil.setHeight(southPanel, "100px");
		ZKUpdateUtil.setHeight(south, "64px");
		ZKUpdateUtil.setHeight(confirmPanel, "32px");
		ZKUpdateUtil.setHeight(statusBar, "32px");
		
		ZKUpdateUtil.setWidth(southPanel, "100%");
		ZKUpdateUtil.setWidth(confirmPanel, "100%");
		ZKUpdateUtil.setWidth(statusBar, "100%");
		
		LayoutUtils.addSclass("status-border", statusBar);
	}
	
	private KeyNamePair[] getDocType()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"SELECT C_Doctype_ID,name  FROM  C_Doctype  " +
					" WHERE  isActive='Y' and docbasetype in ('SOO', 'POR') and AD_Client_ID="+AD_Client_ID
					+" ORDER BY name";	//17 June 09
					
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getDocType
	

	private void setupParameterColumns2() {

		noOfColumn = 6;
		if (maxWidth(MEDIUM_WIDTH-1))
		{
			if (maxWidth(SMALL_WIDTH-1))
				noOfColumn = 2;
			else
				noOfColumn = 4;
		}
		if (noOfColumn == 2)
		{
			Columns columns = new Columns();
			Column column = new Column();
			column.setWidth("35%");
			columns.appendChild(column);
			column = new Column();
			column.setWidth("65%");
			columns.appendChild(column);
			wfLayout.appendChild(columns);
		}		
	}

	protected void setupParameterColumns() {
		noOfColumn = 6;
		if (maxWidth(MEDIUM_WIDTH-1))
		{
			if (maxWidth(SMALL_WIDTH-1))
				noOfColumn = 2;
			else
				noOfColumn = 4;
		}
		if (noOfColumn == 2)
		{
			Columns columns = new Columns();
			Column column = new Column();
			column.setWidth("35%");
			columns.appendChild(column);
			column = new Column();
			column.setWidth("65%");
			columns.appendChild(column);
			parameterLayout.appendChild(columns);
		}
	}
	
	/**
	 *  Dynamic Init (prepare dynamic fields)
	 *  @throws Exception if Lookups cannot be initialized
	 */
	public void dynInit() throws Exception
	{
		AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
		loginUser_ID=Env.getAD_User_ID(Env.getCtx());
		AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		m_AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
		 		
		// Organization filter selection
		int AD_Column_ID = COLUMN_C_PERIOD_AD_ORG_ID; //C_Period.AD_Org_ID (needed to allow org 0)
		MLookup lookupOrg = MLookupFactory.get(Env.getCtx(), form.getWindowNo(), 0, AD_Column_ID, DisplayType.TableDir);
		organizationPick = new WTableDirEditor("AD_Org_ID", true, false, true, lookupOrg);
		//organizationPick.setValue(Env.getAD_Org_ID(Env.getCtx()));
		organizationPick.addValueChangeListener(this);
		organizationPick.setValue(m_AD_Org_ID);
		
		MLookup partnerL = MLookupFactory.get(Env.getCtx(), form.getWindowNo(), 2893 /* C_bpartner.C_bpartner_ID*/,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 192 /* C_BPartner Customers */,
				false, "");
		bpartnerSearch= new WTableDirEditor("C_BPartner_ID", true, false, true,partnerL);
		bpartnerSearch.addValueChangeListener(this);
		
		confirmPanel.addActionListener(this);
		getAPDocType();
		
		AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
							
	}   //  dynInit
	
	protected void onClientInfo()
	{
		if (ClientInfo.isMobile() && form.getPage() != null) 
		{
			if (noOfColumn > 0 && parameterLayout.getRows() != null)
			{
				int t = 6;
				if (maxWidth(MEDIUM_WIDTH-1))
				{
					if (maxWidth(SMALL_WIDTH-1))
						t = 2;
					else
						t = 4;
				}
				if (t != noOfColumn)
				{
					parameterLayout.getRows().detach();
					if (parameterLayout.getColumns() != null)
						parameterLayout.getColumns().detach();
					if (mainLayout.getSouth() != null)
						mainLayout.getSouth().detach();
					if (allocationLayout.getRows() != null)
						allocationLayout.getRows().detach();
					layoutParameterAndSummary();
					form.invalidate();
				}
			}
			
			if (noOfColumn > 0 && wfLayout.getRows() != null)
			{
				int t = 6;
				if (maxWidth(MEDIUM_WIDTH-1))
				{
					if (maxWidth(SMALL_WIDTH-1))
						t = 2;
					else
						t = 4;
				}
				if (t != noOfColumn)
				{
					wfLayout.getRows().detach();
					if (wfLayout.getColumns() != null)
						wfLayout.getColumns().detach();
					if (mainLayout.getSouth() != null)
						mainLayout.getSouth().detach();
					if (allocationLayout.getRows() != null)
						allocationLayout.getRows().detach();
					layoutParameterAndSummary();
					form.invalidate();
				}
			}
		}
	}
	
	/**************************************************************************
	 *  Action Listener.
	 *  - MultiCurrency
	 *  - Allocate
	 *  @param e event
	 */
	
	Boolean isComplete=false;
	boolean isEntered = false; 
	
	public void onEvent(Event e)
	{
		//System.out.println(" source: "+e.getTarget());
		Object source = e.getTarget();
		
		if (e.getTarget().getId().equals(ConfirmPanel.A_OK)) {
			
			//payment_isCheck();
			isComplete=false;
			if(isEntered == false){
				isEntered = true;
				move_isCheck();
			}
		} else if (e.getTarget().getId().equals(ConfirmPanel.A_CANCEL))
		{
			SessionManager.getAppDesktop().closeActiveWindow();

		}
		else if(source == searchDocTypeField)
		{
			search_DocType_ID=0;		
			ListItem listitemproduct = searchDocTypeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				search_DocType_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}	
			loadBPartner();
		}
		else if( source == recommendWinner) {
			
			if( m_AD_WF_Activity_ID > 0){
				if (m_activity == null)
					return;
				
				if(m_activity.getAD_Table_ID() > 0){
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					if(table.getTableName().equals("C_RfQ")){ 
						MRfQ rfq=new MRfQ(Env.getCtx(), m_activity.getRecord_ID(), null);
						
						WMBViewResponseLineForSelectWinner reponseInfo = new WMBViewResponseLineForSelectWinner(rfq.get_ID(), "RFQ Response");
						reponseInfo.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
							public void onEvent(Event event) throws Exception {
							}
						});

					}				
				}
			}
			else{
				return;
			}
		}		
		else if(source == printBtn){ //reqButton
			if( m_AD_WF_Activity_ID > 0){
				if (m_activity == null)
					return;
				
				if(m_activity.getAD_Table_ID() > 0){
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					if(table.getTableName().equals("T_Bill_Checking")){ 						
					}
					if(table.getTableName().equals("C_Order")){ 
						MOrder order=new MOrder(Env.getCtx(),m_activity.getRecord_ID(),null);
						if(!order.isSOTrx())
							printReport(m_activity.getRecord_ID(),"Purchase Order Print",table.getTableName() );
						//else 
							//printReport(m_activity.getRecord_ID(),"Sales Order",table.getTableName() );

					}
					if(table.getTableName().equals("C_RfQ")){ 
						//printReport(m_activity.getRecord_ID(),"Comparative Statement",table.getTableName() );
					}
					if(table.getTableName().equals("M_Requisition")){ 						
					//	MOrder order=new MOrder(Env.getCtx(),m_activity.getRecord_ID(),null);						
						printReport(m_activity.getRecord_ID(),"Purchase Requisition",table.getTableName() );						
					}
				}
			}
			else{
				return;
			}
		}
		else if (source == attachmentBtn)
		{
			if( m_AD_WF_Activity_ID > 0){

				if (m_activity == null)
					return;
				
				if(m_activity.getAD_Table_ID() > 0){
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					if(table.getTableName().equals("T_Bill_Checking")){ 						
					}
					if(table.getTableName().equals("C_Order")){ 
						int AD_Table_ID=MOrder.Table_ID;
						int AD_Attachment_ID=0;
						new WAttachment(form.getWindowNo(),AD_Attachment_ID ,AD_Table_ID , m_activity.getRecord_ID(),null);		
					}	
					if(table.getTableName().equals("M_Requisition")){ 
						int AD_Table_ID=MRequisition.Table_ID;
						int AD_Attachment_ID=0;
						//new WAttachment(form.getWindowNo(),AD_Attachment_ID ,AD_Table_ID , m_activity.getRecord_ID(),null);
						WAttachment viewAttach = new WAttachment(form.getWindowNo(),AD_Attachment_ID ,AD_Table_ID , m_activity.getRecord_ID(),null);
						form.appendChild(viewAttach);
						LayoutUtils.openOverlappedWindow(form, viewAttach, "middle_center");
						
					}
				}
			}
			else{
				return;
			}				
		}
		else if(source == detailBtn){ //reqButton
			if( m_AD_WF_Activity_ID > 0){
				//log.config("Activity=" + m_activity);
				if (m_activity == null)
					return;
				AEnv.zoom(m_activity.getAD_Table_ID(), m_activity.getRecord_ID());
			}
			else{
				return;
			}
		}
		else if(e.getTarget() == bpgField) {
			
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
			loadBPartner();
		}
		else if(e.getTarget() ==selectAll) {
			int pRows = paymentTable.getRowCount();
			
			if(isallselected) {
				for (int i = 0; i < pRows; i++)
				{
					paymentTable.setValueAt(false, i, 0);				
				}
				isallselected= false;
			}else {
				for (int i = 0; i < pRows; i++)
				{
					paymentTable.setValueAt(true, i, 0);				
				}
				isallselected= true;
			}
			
			m_AD_WF_Activity_ID = 0;
			m_activity= null;
			docTypeField.setValue("");
			docNoField.setValue("");
			forwardField.setValue(null);
			forwardField.setEnabled(false);
			forwardTo_ID=0;
			msgField.setValue(null);
			fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
			answer_ID =0 ;
			answerField.setValue(null);
			
		}
		else if (source == answerField){
			answer_ID=0;		
			ListItem listitemproduct = answerField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				answer_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}	
		}
		else if (source == forwardField){
			forwardTo_ID=0;		
			ListItem listitemproduct = forwardField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				forwardTo_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}	
		}		
		else if(e.getTarget() == voidbtn) {
			
			int pRows = paymentTable.getRowCount();
			int cntSelect=0;
			
			int C_Payment_ID=0;
			for (int i = 0; i < pRows; i++)
			{
				//  Payment line is selected				
				//System.out.println("testval: "+paymentTable.getValueAt(i, 0));
				
				if (((Boolean)paymentTable.getValueAt(i, 0)).booleanValue())
				{									
					int loc = (Integer) paymentTable.getValueAt(i, 1);
					C_Payment_ID = (Integer)m_paymentIDList.get(loc-1);					
					cntSelect++;
				}
			}
			
			if(cntSelect ==1 ) {
				MPayment pay=new MPayment(Env.getCtx(), C_Payment_ID, null);
				int voidpay_ID = C_Payment_ID;
				try {
					FDialog.ask(form.getWindowNo(), form,"Void Confirmation", "Do you want to Void Payment- "+pay.getDocumentNo()+"?", new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									try 
									{
										VoidPayment(voidpay_ID);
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
			}else if (cntSelect == 0){
				FDialog.error(form.getWindowNo(), form, "Error", "No Document Selected");
				return;
			}else {
				FDialog.error(form.getWindowNo(), form, "Error", "Multiple Document Selected");
				return;
			}
		}
		else {
			loadBPartner2();
		}
			
	}   //  actionPerformed

	/**
	 *  Table Model Listener.
	 *  - Recalculate Totals
	 *  @param e event
	 */
	int selectedcnt =0;
	int m_AD_WF_Activity_ID=0;
	MWFActivity m_activity= null;
	
	public void tableChanged(WTableModelEvent e)
	{
		boolean isUpdate = (e.getType() == WTableModelEvent.CONTENTS_CHANGED);
		
		if(isUpdate) {
			int row = e.getFirstRow();
			int col = e.getColumn();		
			System.out.println("row: "+row);	
			System.out.println("selectedcnt: "+selectedcnt);			

			if(row >= 0 ) {
			//===============update details panel
			//if(selectedcnt <=1) {
				if (((Boolean)paymentTable.getValueAt(row, 0)).booleanValue())
				{
					int loc = (Integer) paymentTable.getValueAt(row, 1);
					int record_ID = (Integer)m_paymentIDList.get(loc-1);
					
					m_AD_WF_Activity_ID=record_ID ;
					
					Vector line = (Vector) m_activity_List.get(loc-1);						

					int doctype_ID = (Integer)line.get(1);
					int bp_ID = (Integer)line.get(3);
					String docNo = (String)line.get(2);
					BigDecimal amt = (BigDecimal)line.get(5);
					m_activity=new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, null);
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					
					if(doctype_ID > 0){
						MDocType dt= new MDocType(Env.getCtx(),doctype_ID,null);
						docTypeField.setValue(dt.getName());
					}
					
					//==============================Added on 2020-05-11 by shusmita
					if(table.getTableName().equals("T_Bill_Checking")){
						MBillChecking bl=new MBillChecking(Env.getCtx(),m_activity.getRecord_ID(),null);
						String billType=bl.getbillType();
						String paymentType=bl.getBill_Payment_Type();
						Timestamp expectedPaymentDate=bl.getE_Payment_date();
						//otherInfoField.setValue(billType+"|"+paymentType+"|"+expectedPaymentDate);
						docTypeField.setValue(docTypeField.getValue()+"|"+billType+"|"+paymentType+"|"+expectedPaymentDate);

					}
					//=====End
					docNoField.setValue(docNo);
					
					String history = getApprovalHistory(m_AD_WF_Activity_ID);

					fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'>"+history+"</div>");

					msgField.setValue(null);
					
					forwardField.removeAllItems();
					
					KeyNamePair[] forwardToPair = getForward(m_activity.getAD_User_ID(),m_activity.getRecord_ID(),table); 

					for (int k = 0; k < forwardToPair.length; k++)
					{
						forwardField.appendItem(forwardToPair[k].getName(), forwardToPair[k]);
						/*if(forwardToPair !=null && forwardToPair.length ==2)
						{	
							if(forwardToPair[k].getKey() != -1)
							{
								forwardField.setSelectedIndex(1);
								forwardTo_ID=forwardToPair[k].getKey();
							}
						}*/
					}															
				}else {
					
				}
			//}else {
				
			//}	
			}
		}
		
		//==================update result
		ismultiselect= false;
		int pRows = paymentTable.getRowCount();
		int cntSelect=0;
		for (int i = 0; i < pRows; i++)
		{
			if (((Boolean)paymentTable.getValueAt(i, 0)).booleanValue())
			{																		
				cntSelect++;
				if(cntSelect > 1) {
					ismultiselect= true;
					recommendWinner.setEnabled(false);
					break;
				}else {
					int loc = (Integer) paymentTable.getValueAt(i, 1);
					int record_ID = (Integer)m_paymentIDList.get(loc-1);
					
					Vector line = (Vector)m_activity_List.get(i); //mrList
					
					m_AD_WF_Activity_ID=(Integer)line.get(0);
					int doctype_ID = (Integer)line.get(1);
					int bp_ID = (Integer)line.get(3);
					String docNo = (String)line.get(2);
					BigDecimal amt = (BigDecimal)line.get(5);
					m_activity=new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, null);
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					System.out.println(table.get_TableName());
					
					
					
					if(doctype_ID > 0){
						MDocType dt= new MDocType(Env.getCtx(),doctype_ID,null);
						docTypeField.setValue(dt.getName());
					}
					
					//==============================Added on 2020-05-11 by shusmita
					if(table.getTableName().equals("T_Bill_Checking")){
						MBillChecking bl=new MBillChecking(Env.getCtx(),m_activity.getRecord_ID(),null);
						String billType=bl.getbillType();
						String paymentType=bl.getBill_Payment_Type();
						Timestamp expectedPaymentDate=bl.getE_Payment_date();
						//otherInfoField.setValue(billType+"|"+paymentType+"|"+expectedPaymentDate);
						docTypeField.setValue(docTypeField.getValue()+"|"+billType+"|"+paymentType+"|"+expectedPaymentDate);

					}
					//=====End
					docNoField.setValue(docNo);
					
					String history = getApprovalHistory(m_AD_WF_Activity_ID);

					fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'>"+history+"</div>");

					msgField.setValue(null);
					
					forwardField.removeAllItems();
					
					KeyNamePair[] forwardToPair = getForward(m_activity.getAD_User_ID(),m_activity.getRecord_ID(),table); 
					
					for (int k = 0; k < forwardToPair.length; k++)
					{
						forwardField.appendItem(forwardToPair[k].getName(), forwardToPair[k]);
						/*if(forwardToPair !=null && forwardToPair.length ==2)
						{	
							if(forwardToPair[k].getKey() != -1)
							{
								forwardField.setSelectedIndex(1);
								forwardTo_ID=forwardToPair[k].getKey();
							}
						}*/
					}	
					if(table.getTableName().equals("C_RfQ")) {
						approverCnt= forwardToPair.length;
					}
				}
			}
		}
		
		if(cntSelect >0) {
		
		if(ismultiselect) {
			m_AD_WF_Activity_ID = 0;
			m_activity= null;
			docTypeField.setValue("");
			docNoField.setValue("");
			forwardField.setValue(null);
			forwardField.setEnabled(false);
			forwardTo_ID=0;
			msgField.setValue(null);
			fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
			answer_ID =0 ;
			answerField.setValue(null);
			
			detailBtn.setEnabled(false);
			printBtn.setEnabled(false);		
			attachmentBtn.setEnabled(false);
			recommendWinner.setEnabled(false);		
		}else {
			detailBtn.setEnabled(true);
			printBtn.setEnabled(true);
			attachmentBtn.setEnabled(true);
			forwardField.setEnabled(true);
			if(m_activity.getAD_Table().getTableName().equals("C_RfQ")  ) { //&& approverCnt <= 1
				recommendWinner.setEnabled(true);
			}else {
				recommendWinner.setEnabled(false);
			}

		}
		}else {
			m_AD_WF_Activity_ID = 0;
			m_activity= null;
			docTypeField.setValue("");
			docNoField.setValue("");
			forwardField.setValue(null);
			forwardField.setEnabled(false);
			forwardTo_ID=0;
			msgField.setValue(null);
			fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
			answer_ID =0 ;
			answerField.setValue(null);
			
			detailBtn.setEnabled(false);
			printBtn.setEnabled(false);		
			attachmentBtn.setEnabled(false);
			recommendWinner.setEnabled(false);
		}
		
	}   //  tableChanged
	
	/**
	 *  Vetoable Change Listener.
	 *  - Business Partner
	 *  - Currency
	 * 	- Date
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value == null && (!name.equals("C_Charge_ID")||!name.equals("C_DocType_ID") ))
			return;
		
		// Organization
		if (name.equals("AD_Org_ID"))
		{
			m_AD_Org_ID = ((Integer) value).intValue();
			
			loadBPartner();
		}
		//		Charge
		else if (name.equals("C_Charge_ID") )
		{
			
		}
		
		else if (((String) name).equals("Number")) 	{		
			searchAmt=(BigDecimal)searchAmtField.getValue();
			loadBPartner();
		}

		else if (name.equals("C_DocType_ID") )
		{
			
		}

		//  BPartner
		if (name.equals("C_BPartner_ID"))
		{
			bpartnerSearch.setValue(value);
			m_C_BPartner_ID = ((Integer)value).intValue();
			loadBPartner();
		}
		//	Currency
		else if (name.equals("C_Currency_ID"))
		{
			
		}
		//	Date for Multi-Currency
		else if (name.equals("Date") && multiCurrency.isSelected())
			loadBPartner();
	}   //  vetoableChange
	
	private void setAllocateButton() {
		
	}
	/**
	 *  Load Business Partner Info
	 *  - Payments
	 *  - Invoices
	 */
	private ArrayList	m_activity_List = new ArrayList();

	private void loadBPartner ()
	{
		//checkBPartner();
		System.out.println(" org : "+m_AD_Org_ID);
		m_activity_List.clear();
		Vector<Vector<Object>> data = getPaymentData(multiCurrency.isSelected(), dateField.getValue(), paymentTable);
		Vector<String> columnNames = getPaymentColumnNames(multiCurrency.isSelected());
		
		paymentTable.clear();
		
		//  Remove previous listeners
		paymentTable.getModel().removeTableModelListener(this);
		
		//  Set Model
		ListModelTable modelP = new ListModelTable(data);
		modelP.addTableModelListener(this);
		paymentTable.setData(modelP, columnNames);
		setPaymentColumnClass(paymentTable, multiCurrency.isSelected());
		
		calculate();
		
		statusBar.getChildren().clear();
	}   //  loadBPartner
	
	private void loadBPartner2 ()
	{
		//checkBPartner();
		System.out.println(" org : "+m_AD_Org_ID);
		m_activity_List.clear();
		Vector<Vector<Object>> data = getPaymentData2(multiCurrency.isSelected(), dateField.getValue(), paymentTable);
		Vector<String> columnNames = getPaymentColumnNames(multiCurrency.isSelected());
		
		paymentTable.clear();
		
		//  Remove previous listeners
		paymentTable.getModel().removeTableModelListener(this);
		
		//  Set Model
		ListModelTable modelP = new ListModelTable(data);
		modelP.addTableModelListener(this);
		paymentTable.setData(modelP, columnNames);
		setPaymentColumnClass(paymentTable, multiCurrency.isSelected());
		
		calculate();
		
		statusBar.getChildren().clear();
	}   //  loadBPartner
	
	public void calculate()
	{
		
	}
	
	/**************************************************************************
	 *  Save Data
	 */
	private MAllocationHdr saveData()
	{
		if (m_AD_Org_ID > 0)
			Env.setContext(Env.getCtx(), form.getWindowNo(), "AD_Org_ID", m_AD_Org_ID);
		else
			Env.setContext(Env.getCtx(), form.getWindowNo(), "AD_Org_ID", "");
		try
		{
			final MAllocationHdr[] allocation = new MAllocationHdr[1];
			Trx.run(new TrxRunnable() 
			{
				public void run(String trxName)
				{
					statusBar.getChildren().clear();
					
				}
			});
			
			return allocation[0];
		}
		catch (Exception e)
		{
			FDialog.error(form.getWindowNo(), form, "Error", e.getLocalizedMessage());
			return null;
		}
	}   //  saveData
	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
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
	
	
	String orderBy = null;
	int answer_ID=0;
	private	MColumn 			m_column = null;
	
	int doctype_asc=0;
	int rcvDate_asc=0;
	int docNo_asc=0;
	int bp_asc=0;
	int amt_asc=0;
	int prepared_asc=0;
	int search_DocType_ID = 0;
	int search_BPartner_ID = 0;
	BigDecimal searchAmt=null;
	int searchBy_ID=0;
	String searchDocumentno = null;
	
	int forwardTo_ID=0;
	
	int lrcvOrg_asc=0;
	
	public Vector<Vector<Object>> getPaymentData(boolean isMultiCurrency, Object date, IMiniTable paymentTable)
	{		
		AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");

		m_paymentIDList.clear();
		m_printbtnList.clear();
		m_voidbtnList.clear();
		reversebtnList.clear();
		hm.clear();
		int sl=1;
		String extrawheresql="";
		
		Date date2 = null;
		Timestamp createdFrom = null;		
		if (createdQFrom.getValue() != null)
		{
			date2 = createdQFrom.getValue();
			createdFrom = new Timestamp(date2.getTime());
			extrawheresql=extrawheresql+" and pay.DateTrx >=  '"+createdFrom+"' ";
		}
		Timestamp createdTo = null;
		if (createdQTo.getValue() != null)
		{
			date2 = createdQTo.getValue();
			createdTo = new Timestamp(date2.getTime());
			extrawheresql=extrawheresql+" and pay.DateTrx <=  '"+createdTo+"' ";
		}		
		if(m_C_BPartner_ID >0) {
			
			extrawheresql=extrawheresql+" and pay.C_Bpartner_ID = "+m_C_BPartner_ID+" ";
		}
			
		if(C_BP_Group_ID >0) {	        	
			extrawheresql=extrawheresql+" and bp.C_BP_Group_ID ="+C_BP_Group_ID+" ";	        	
        }
		
		System.out.println(" org : "+m_AD_Org_ID);

		Vector<Vector<Object>> data = new Vector<Vector<Object>>();
		/*StringBuilder sql = new StringBuilder(" Select pay.C_payment_ID, "
				+ " pay.DocumentNo,pay.DateAcct,bp.value, "
						+ " bp.name, pay.instrumentdate,pay.payAmt "
						    +" from 	C_payment pay "
						    + " join C_Bpartner bp on(bp.C_Bpartner_ID = pay.C_Bpartner_ID) "
						    + " where pay.AD_Org_ID = "+m_AD_Org_ID+" and pay.Docstatus='IP' "
						    		+ " and pay.C_DocType_ID = "+C_DocType_ID);
		*/
		
		String sqlCondition="";
		String sqlOrderBy=" activityCreatedDate ";
		
		if(search_DocType_ID > 0){
			sqlCondition=sqlCondition+" and docType_ID = "+search_DocType_ID;
		}
		
		if(m_C_BPartner_ID > 0){
			sqlCondition=sqlCondition+" and  C_BPartner_ID = "+m_C_BPartner_ID;
		}
		if(searchAmt != null ){
				sqlCondition=sqlCondition+" and  amount = "+searchAmt;			
		}
		if(searchDocumentno != null && !searchDocumentno.equals("") ){
				sqlCondition=sqlCondition+" and  documentno = '"+searchDocumentno+"'";
		}
		if(m_AD_Org_ID > 0) {
			sqlCondition=sqlCondition+" and  AD_Org_ID =  "+m_AD_Org_ID+" ";			
		}
		
		 Timestamp rcvDateFrom = createdFrom;
		 Timestamp rcvDateTo = createdTo;
		 
		if(rcvDateFrom != null){
			Timestamp prevDay = new Timestamp(rcvDateFrom.getTime() - (1000 * 60 * 60 * 24));
			sqlCondition=sqlCondition+" and  activityCreatedDate > '"+prevDay+"'";
		}
		if(rcvDateTo != null){
			Timestamp nextDay = new Timestamp(rcvDateTo.getTime() + (1000 * 60 * 60 * 24));
			sqlCondition=sqlCondition+" and  activityCreatedDate < '"+nextDay+"'";
		}
		
		

		//=============Order by =====
		
		if(orderBy != null && orderBy.equals("ldocType")){ 
			sqlOrderBy = " docTypeName asc ";
			if (doctype_asc == 1) 	sqlOrderBy = " docTypeName desc";
		}
		else if(orderBy != null &&  orderBy.equals("ldocNo")){ 
			sqlOrderBy = " documentno asc ";
			if (docNo_asc == 1) 	sqlOrderBy = " documentno desc";
		}
		else if(orderBy != null && orderBy.equals("lBP")){ 
			sqlOrderBy = " bpname asc ";
			if (bp_asc == 1) 	sqlOrderBy = " bpname desc";
		}
		else if(orderBy != null && orderBy.equals("lAmt")){ 
			sqlOrderBy = " amount asc ";
			if (amt_asc == 1) 	sqlOrderBy = " amount desc";
		}
		else if(orderBy != null && orderBy.equals("lPreparedBy")){ 
			sqlOrderBy = " preparedBy_name asc ";
			if (prepared_asc == 1) 	sqlOrderBy = " preparedBy_name desc";

		}
		else if(orderBy != null && orderBy.equals("lrcvDate")){ 
			sqlOrderBy = " activityCreatedDate asc ";
			if (rcvDate_asc == 1) 	sqlOrderBy = " activityCreatedDate desc";
		}
		else if(orderBy != null && orderBy.equals("lrcvOrg")){ 
			sqlOrderBy = " ad_org_ID asc ";
			if (lrcvOrg_asc == 1) 	sqlOrderBy = " ad_org_ID desc";
		}
		
		
		StringBuilder sql =new StringBuilder( "Select AD_WF_Activity_ID,docType_ID,documentno,C_BPartner_ID,preparedby_ID,amount,activityCreatedDate "
				+ " ,(Select name from C_DocType where C_DocType_ID=docType_ID) as docTypeName"
				+ " ,(Select name from C_BPartner bp where bp.C_BPartner_ID=main.C_BPartner_ID) as bpname"
				+ " ,(Select case when pu.C_BPartner_ID > 0 then (Select name from C_BPartner bp where bp.C_BPartner_ID=pu.C_BPartner_ID)"
				+ " else pu.name end from ad_user pu where pu.AD_User_ID=main.preparedby_ID ) as preparedBy_name"
				+ " ,ad_org_ID "
				+ " From ("
				+ " SELECT 	AD_WF_Activity_ID,a.updated as activityCreatedDate"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.C_DocType_ID when tb.tablename = 'M_Requisition' then rq.C_DocType_ID "
				+ " when tb.tablename = 'T_Bill_Checking' then bl.C_DocType_ID "
				+ " when tb.tablename = 'C_RfQ' then rf.C_DocType_ID "

				+ "   when tb.tablename = 'C_Invoice' then inv.C_DocType_ID    " //===Ayesha for C_Payment table

				+ "end) as docType_ID"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.documentno when tb.tablename = 'M_Requisition' then rq.documentno "
				+ " when tb.tablename = 'T_Bill_Checking' then bl.documentno "
				+ " when tb.tablename = 'C_RfQ' then rf.documentno "

				+ " when tb.tablename = 'C_Invoice' then inv.documentno " //===Ayesha for C_Payment table

				+ " end) as documentno"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.C_BPartner_ID  "
				+ " when tb.tablename = 'M_Requisition' then (Select C_BPartner_ID from ad_user usr where usr.ad_user_ID=rq.AD_User_ID)"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.C_BPartner_ID "
				+ " when tb.tablename = 'C_RfQ' then rf.C_BPartner_ID "

				+ " when tb.tablename = 'C_Invoice' then inv.C_BPartner_ID " //===Ayesha for C_Payment table

				+ " end) as C_BPartner_ID"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.grandtotal when tb.tablename = 'M_Requisition' then rq.totallines"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.net_payable"
				+ " when tb.tablename = 'C_Invoice' then inv.grandtotal " //===Ayesha for C_Payment table

				+ "  end) as amount"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.createdby  when tb.tablename = 'M_Requisition' then rq.createdby"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.checked_by_ID"
				+ " when tb.tablename = 'C_RfQ' then rf.createdby "

				+ " when tb.tablename = 'C_Invoice' then inv.createdby " //===Ayesha for C_Payment table

				+ "  end) as preparedby_ID"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.ad_org_ID  when tb.tablename = 'M_Requisition' then rq.ad_org_ID"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.ad_org_ID"
				+ " when tb.tablename = 'C_Invoice' then inv.ad_org_ID " //===Ayesha for C_Payment table
				+ " when tb.tablename = 'C_RfQ' then rf.ad_org_ID " //===Ayesha for C_Payment table

				+ "  end) as ad_org_ID"
				+ ""
				+ ""
				+ " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " Left Join C_Order ordr on (tb.tablename = 'C_Order' and ordr.C_Order_ID = a.record_ID)"
				+ " Left Join M_Requisition rq on (tb.tablename = 'M_Requisition' and rq.M_Requisition_ID = a.record_ID)"
				+ " Left Join T_Bill_Checking bl on (tb.tablename = 'T_Bill_Checking' and bl.T_Bill_Checking_ID = a.record_ID)"
				+ " Left Join C_RFQ rf on (tb.tablename = 'C_RfQ' and rf.C_RFQ_ID = a.record_ID)"

				+ " Left Join C_Invoice inv on (tb.tablename = 'C_Invoice' and inv.C_Invoice_ID = a.record_ID)" //===Ayesha for C_Payment table

				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID="+AD_Client_ID
				+ " AND (a.AD_User_ID=?) "
				+ " AND (case when tb.tablename = 'C_Order' then ordr.C_Order_ID  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.T_Bill_Checking_ID "
				+ "	when tb.tablename = 'C_RfQ' then rf.C_RfQ_ID"

				+ " when tb.tablename = 'C_Invoice' then inv.C_Invoice_ID  " //===Ayesha for C_Payment table

				+ " end) is not null"
				+ " ORDER BY a.Created ) main"
				+ " where 1=1 "+sqlCondition
				+ " order by "+sqlOrderBy) ;
		
		
		
		
		
		/*
		
		if(extrawheresql !=null && !extrawheresql.isBlank()) {
        	
        	sql.append(extrawheresql);
        }    		
		sql.append(" ORDER BY pay.DateTrx,pay.DocumentNo");
		*/
		
		// role security
		//sql = new StringBuilder( MRole.getDefault(Env.getCtx(), false).addAccessSQL( sql.toString(), "p", MRole.SQL_FULLYQUALIFIED, MRole.SQL_RO ) );
		
		//if (log.isLoggable(Level.FINE)) log.fine("PaySQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt (1, AD_User_ID);
			rs = pstmt.executeQuery();
			sl=1;
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(Boolean.FALSE); 
				//line.add(rs.getInt(1));
				//String sll= ""+sl;
				line.add(sl);
				MOrg org = new MOrg(Env.getCtx(),rs.getInt(11), null);
				line.add(org.getName());
				DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
		        String datePay = dateFormat.format(rs.getTimestamp(7));
				line.add(datePay); 
				MDocType doctype = new MDocType(Env.getCtx(),rs.getInt(2), null );
				line.add(doctype.getName()); 				
				line.add(rs.getString(3)); 
				MBPartner partner = new MBPartner(Env.getCtx(), rs.getInt(4), null);
				line.add(partner.getName());
				line.add(rs.getBigDecimal(6)); //===amount				
				MBPartner preparedBy= null;
				if( rs.getInt(5) > 0){
					MUser puser = new MUser (Env.getCtx(), rs.getInt(5),null);
					if(puser.getC_BPartner_ID()>0)
						preparedBy = new MBPartner(Env.getCtx(), puser.getC_BPartner_ID(), null);
				}
				if(preparedBy != null) {
					line.add(preparedBy.getName());
				}else {
					line.add("");
				}
				MWFActivity activity=new MWFActivity(Env.getCtx(),rs.getInt(1),null);
				MTable table=new MTable (Env.getCtx(),activity.getAD_Table_ID(),null);
				if(table.getTableName().equals("T_Bill_Checking")){
					MBillChecking blchk = new MBillChecking (Env.getCtx(),activity.getRecord_ID(),null);
					//expectedDatelabel.setValue(""+blchk.getE_Payment_date());	
					SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd hh.mm aa");
			    	String dateString2 = dateFormat2.format(blchk.getE_Payment_date()).toString();
			    	line.add(""+dateString2);
				}
				else if(table.getTableName().equals("M_Requisition")){
					MRequisition req = new MRequisition (Env.getCtx(),activity.getRecord_ID(),null);
					//expectedDatelabel.setValue(""+req.getDateRequired());
					SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd hh.mm aa");
					String dateString2 = dateFormat2.format(req.getDateRequired()).toString();
			    	line.add(""+dateString2);
				}else {
					line.add("");
				}
				data.add(line);
				m_paymentIDList.add(rs.getInt(1));
				
				
				Vector line1 = new Vector();
				line1.add(rs.getInt(1)); //==AD_WF_Activity_ID
				line1.add(rs.getInt(2)); //== docType_ID
				line1.add(rs.getString(3)); //=== documentno
				line1.add(rs.getInt(4)); //==== C_BPartner_ID
				line1.add(rs.getInt(5)); //==== preparedby_ID
				line1.add(rs.getBigDecimal(6)); //===amount
				line1.add(rs.getTimestamp(7)); //===activityCreatedDate

				line1.add(rs.getInt(11)); //==== org_ID

				m_activity_List.add (line1);
				
				sl=sl+1;
				//System.out.println("sl "+sl);

			}
		}
		catch (SQLException e)
		{
			System.out.println(e.getMessage());
		}
		finally
		{
			DB.close(rs, pstmt);
		}
		
		return data;
	}
	
	public Vector<Vector<Object>> getPaymentData2(boolean isMultiCurrency, Object date, IMiniTable paymentTable)
	{		
		AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");

		m_paymentIDList.clear();
		m_printbtnList.clear();
		m_voidbtnList.clear();
		reversebtnList.clear();
		hm.clear();
		int sl=1;
		String extrawheresql="";
		
		Date date2 = null;
		Timestamp createdFrom = null;		
		if (createdQFrom.getValue() != null)
		{
			date2 = createdQFrom.getValue();
			createdFrom = new Timestamp(date2.getTime());
			extrawheresql=extrawheresql+" and pay.DateTrx >=  '"+createdFrom+"' ";
		}
		Timestamp createdTo = null;
		if (createdQTo.getValue() != null)
		{
			date2 = createdQTo.getValue();
			createdTo = new Timestamp(date2.getTime());
			extrawheresql=extrawheresql+" and pay.DateTrx <=  '"+createdTo+"' ";
		}		
		if(m_C_BPartner_ID >0) {
			
			extrawheresql=extrawheresql+" and pay.C_Bpartner_ID = "+m_C_BPartner_ID+" ";
		}
			
		if(C_BP_Group_ID >0) {	        	
			extrawheresql=extrawheresql+" and bp.C_BP_Group_ID ="+C_BP_Group_ID+" ";	        	
        }
		
		System.out.println(" org : "+m_AD_Org_ID);

		Vector<Vector<Object>> data = new Vector<Vector<Object>>();
		/*StringBuilder sql = new StringBuilder(" Select pay.C_payment_ID, "
				+ " pay.DocumentNo,pay.DateAcct,bp.value, "
						+ " bp.name, pay.instrumentdate,pay.payAmt "
						    +" from 	C_payment pay "
						    + " join C_Bpartner bp on(bp.C_Bpartner_ID = pay.C_Bpartner_ID) "
						    + " where pay.AD_Org_ID = "+m_AD_Org_ID+" and pay.Docstatus='IP' "
						    		+ " and pay.C_DocType_ID = "+C_DocType_ID);
		*/
		
		String sqlCondition="";
		String sqlOrderBy=" activityCreatedDate ";
		
		if(search_DocType_ID > 0){
			sqlCondition=sqlCondition+" and docType_ID = "+search_DocType_ID;
		}
		
		if(m_C_BPartner_ID > 0){
			sqlCondition=sqlCondition+" and  C_BPartner_ID = "+m_C_BPartner_ID;
		}
		if(searchAmt != null ){
				sqlCondition=sqlCondition+" and  amount = "+searchAmt;			
		}
		if(searchDocumentno != null && !searchDocumentno.equals("") ){
				sqlCondition=sqlCondition+" and  documentno = '"+searchDocumentno+"'";
		}
		if(m_AD_Org_ID > 0) {
			sqlCondition=sqlCondition+" and  AD_Org_ID =  "+m_AD_Org_ID+" ";			
		}
		
		 Timestamp rcvDateFrom = createdFrom;
		 Timestamp rcvDateTo = createdTo;
		 
		if(rcvDateFrom != null){
			Timestamp prevDay = new Timestamp(rcvDateFrom.getTime() - (1000 * 60 * 60 * 24));
			sqlCondition=sqlCondition+" and  activityCreatedDate > '"+prevDay+"'";
		}
		if(rcvDateTo != null){
			Timestamp nextDay = new Timestamp(rcvDateTo.getTime() + (1000 * 60 * 60 * 24));
			sqlCondition=sqlCondition+" and  activityCreatedDate < '"+nextDay+"'";
		}
		
		

		//=============Order by =====
		
		if(orderBy != null && orderBy.equals("ldocType")){ 
			sqlOrderBy = " docTypeName asc ";
			if (doctype_asc == 1) 	sqlOrderBy = " docTypeName desc";
		}
		else if(orderBy != null &&  orderBy.equals("ldocNo")){ 
			sqlOrderBy = " documentno asc ";
			if (docNo_asc == 1) 	sqlOrderBy = " documentno desc";
		}
		else if(orderBy != null && orderBy.equals("lBP")){ 
			sqlOrderBy = " bpname asc ";
			if (bp_asc == 1) 	sqlOrderBy = " bpname desc";
		}
		else if(orderBy != null && orderBy.equals("lAmt")){ 
			sqlOrderBy = " amount asc ";
			if (amt_asc == 1) 	sqlOrderBy = " amount desc";
		}
		else if(orderBy != null && orderBy.equals("lPreparedBy")){ 
			sqlOrderBy = " preparedBy_name asc ";
			if (prepared_asc == 1) 	sqlOrderBy = " preparedBy_name desc";

		}
		else if(orderBy != null && orderBy.equals("lrcvDate")){ 
			sqlOrderBy = " activityCreatedDate asc ";
			if (rcvDate_asc == 1) 	sqlOrderBy = " activityCreatedDate desc";
		}
		else if(orderBy != null && orderBy.equals("lrcvOrg")){ 
			sqlOrderBy = " ad_org_ID asc ";
			if (lrcvOrg_asc == 1) 	sqlOrderBy = " ad_org_ID desc";
		}
		
		
		StringBuilder sql =new StringBuilder( "Select AD_WF_Activity_ID,docType_ID,documentno,C_BPartner_ID,preparedby_ID,amount,activityCreatedDate "
				+ " ,(Select name from C_DocType where C_DocType_ID=docType_ID) as docTypeName"
				+ " ,(Select name from C_BPartner bp where bp.C_BPartner_ID=main.C_BPartner_ID) as bpname"
				+ " ,(Select case when pu.C_BPartner_ID > 0 then (Select name from C_BPartner bp where bp.C_BPartner_ID=pu.C_BPartner_ID)"
				+ " else pu.name end from ad_user pu where pu.AD_User_ID=main.preparedby_ID ) as preparedBy_name"
				+ " ,ad_org_ID "
				+ " From ("
				+ " SELECT 	AD_WF_Activity_ID,a.updated as activityCreatedDate"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.C_DocType_ID when tb.tablename = 'M_Requisition' then rq.C_DocType_ID "
				+ " when tb.tablename = 'T_Bill_Checking' then bl.C_DocType_ID "
				+ "   when tb.tablename = 'C_Invoice' then inv.C_DocType_ID    " //===Ayesha for C_Payment table

				+ "end) as docType_ID"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.documentno when tb.tablename = 'M_Requisition' then rq.documentno "
				+ " when tb.tablename = 'T_Bill_Checking' then bl.documentno "
				+ " when tb.tablename = 'C_Invoice' then inv.documentno " //===Ayesha for C_Payment table

				+ " end) as documentno"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.C_BPartner_ID  "
				+ " when tb.tablename = 'M_Requisition' then (Select C_BPartner_ID from ad_user usr where usr.ad_user_ID=rq.AD_User_ID)"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.C_BPartner_ID "
				+ " when tb.tablename = 'C_Invoice' then inv.C_BPartner_ID " //===Ayesha for C_Payment table

				+ " end) as C_BPartner_ID"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.grandtotal when tb.tablename = 'M_Requisition' then rq.totallines"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.net_payable"
				+ " when tb.tablename = 'C_Invoice' then inv.grandtotal " //===Ayesha for C_Payment table

				+ "  end) as amount"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.createdby  when tb.tablename = 'M_Requisition' then rq.createdby"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.checked_by_ID"
				+ " when tb.tablename = 'C_Invoice' then inv.createdby " //===Ayesha for C_Payment table

				+ "  end) as preparedby_ID"
				+ " ,(case 	when tb.tablename = 'C_Order' then ordr.ad_org_ID  when tb.tablename = 'M_Requisition' then rq.ad_org_ID"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.ad_org_ID"
				+ " when tb.tablename = 'C_Invoice' then inv.ad_org_ID " //===Ayesha for C_Payment table

				+ "  end) as ad_org_ID"
				+ ""
				+ ""
				+ " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " Left Join C_Order ordr on (tb.tablename = 'C_Order' and ordr.C_Order_ID = a.record_ID)"
				+ " Left Join M_Requisition rq on (tb.tablename = 'M_Requisition' and rq.M_Requisition_ID = a.record_ID)"
				+ " Left Join T_Bill_Checking bl on (tb.tablename = 'T_Bill_Checking' and bl.T_Bill_Checking_ID = a.record_ID)"
				+ " Left Join C_Invoice inv on (tb.tablename = 'C_Invoice' and inv.C_Invoice_ID = a.record_ID)" //===Ayesha for C_Payment table

				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID="+AD_Client_ID
				+ " AND (a.AD_User_ID=?) "
				+ " AND (case when tb.tablename = 'C_Order' then ordr.C_Order_ID  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.T_Bill_Checking_ID "
				+ " when tb.tablename = 'C_Invoice' then inv.C_Invoice_ID  " //===Ayesha for C_Payment table

				+ " end) is not null"
				+ " ORDER BY a.Created ) main"
				+ " where 1=1 "//+sqlCondition
				+ " order by "+sqlOrderBy) ;
		
		
		
		
		
		/*
		
		if(extrawheresql !=null && !extrawheresql.isBlank()) {
        	
        	sql.append(extrawheresql);
        }    		
		sql.append(" ORDER BY pay.DateTrx,pay.DocumentNo");
		*/
		
		// role security
		//sql = new StringBuilder( MRole.getDefault(Env.getCtx(), false).addAccessSQL( sql.toString(), "p", MRole.SQL_FULLYQUALIFIED, MRole.SQL_RO ) );
		
		//if (log.isLoggable(Level.FINE)) log.fine("PaySQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt (1, AD_User_ID);
			rs = pstmt.executeQuery();
			sl=1;
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(Boolean.FALSE); 
				//line.add(rs.getInt(1));
				//String sll= ""+sl;
				line.add(sl);
				MOrg org = new MOrg(Env.getCtx(),rs.getInt(11), null);
				line.add(org.getName());
				DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
		        String datePay = dateFormat.format(rs.getTimestamp(7));
				line.add(datePay); 
				MDocType doctype = new MDocType(Env.getCtx(),rs.getInt(2), null );
				line.add(doctype.getName()); 				
				line.add(rs.getString(3)); 
				MBPartner partner = new MBPartner(Env.getCtx(), rs.getInt(4), null);
				line.add(partner.getName());
				line.add(rs.getBigDecimal(6)); //===amount				
				MBPartner preparedBy= null;
				if( rs.getInt(5) > 0){
					MUser puser = new MUser (Env.getCtx(), rs.getInt(5),null);
					if(puser.getC_BPartner_ID()>0)
						preparedBy = new MBPartner(Env.getCtx(), puser.getC_BPartner_ID(), null);
				}
				if(preparedBy != null) {
					line.add(preparedBy.getName());
				}else {
					line.add("");
				}
				MWFActivity activity=new MWFActivity(Env.getCtx(),rs.getInt(1),null);
				MTable table=new MTable (Env.getCtx(),activity.getAD_Table_ID(),null);
				if(table.getTableName().equals("T_Bill_Checking")){
					MBillChecking blchk = new MBillChecking (Env.getCtx(),activity.getRecord_ID(),null);
					//expectedDatelabel.setValue(""+blchk.getE_Payment_date());	
					SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd hh.mm aa");
			    	String dateString2 = dateFormat2.format(blchk.getE_Payment_date()).toString();
			    	line.add(""+dateString2);
				}
				else if(table.getTableName().equals("M_Requisition")){
					MRequisition req = new MRequisition (Env.getCtx(),activity.getRecord_ID(),null);
					//expectedDatelabel.setValue(""+req.getDateRequired());
					SimpleDateFormat dateFormat2 = new SimpleDateFormat("yyyy-MM-dd hh.mm aa");
					String dateString2 = dateFormat2.format(req.getDateRequired()).toString();
			    	line.add(""+dateString2);
				}else {
					line.add("");
				}
				data.add(line);
				m_paymentIDList.add(rs.getInt(1));
				
				
				Vector line1 = new Vector();
				line1.add(rs.getInt(1)); //==AD_WF_Activity_ID
				line1.add(rs.getInt(2)); //== docType_ID
				line1.add(rs.getString(3)); //=== documentno
				line1.add(rs.getInt(4)); //==== C_BPartner_ID
				line1.add(rs.getInt(5)); //==== preparedby_ID
				line1.add(rs.getBigDecimal(6)); //===amount
				line1.add(rs.getTimestamp(7)); //===activityCreatedDate

				line1.add(rs.getInt(11)); //==== org_ID

				m_activity_List.add (line1);
				
				sl=sl+1;
				//System.out.println("sl "+sl);

			}
		}
		catch (SQLException e)
		{
			System.out.println(e.getMessage());
		}
		finally
		{
			DB.close(rs, pstmt);
		}
		
		return data;
	}
	
	public Vector<String> getPaymentColumnNames(boolean isMultiCurrency)
	{	
		//  Header Info
		Vector<String> columnNames = new Vector<String>();
		columnNames.add(Msg.getMsg(Env.getCtx(), "Select"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Serial No"));
		columnNames.add("Organization");
		columnNames.add(Msg.getMsg(Env.getCtx(), "Receive Date"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Document Type"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Document No"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Business Partner"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Amount")); 
		columnNames.add(Msg.getMsg(Env.getCtx(), "Prepared By"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Expected Date"));
	//	columnNames.add(Msg.getMsg(Env.getCtx(), "Cheque No"));
	//	columnNames.add(Msg.getMsg(Env.getCtx(), "Ref. No."));
	//	columnNames.add(Msg.getMsg(Env.getCtx(), "Amount")); 
	//	columnNames.add(Msg.getMsg(Env.getCtx(), "Remarks")); 
		//columnNames.add(Msg.getMsg(Env.getCtx(), "Print MR")); 
	//	columnNames.add(Msg.getMsg(Env.getCtx(), "Void")); 
		//columnNames.add(Msg.getMsg(Env.getCtx(), "Reverse")); 		
		return columnNames;
	}
	
	public void setPaymentColumnClass(IMiniTable paymentTable, boolean isMultiCurrency)
	{
		int i = 0;
		paymentTable.setColumnClass(i++, Boolean.class, false);         //  0-Selection
		paymentTable.setColumnClass(i++, Integer.class, true);         //  0-Selection
		paymentTable.setColumnClass(i++, String.class, true);        //  1-TrxDate
		paymentTable.setColumnClass(i++, String.class, true);           //  2-Value		
		paymentTable.setColumnClass(i++, String.class, true);       //  3-ConvAmt
		paymentTable.setColumnClass(i++, String.class, true);       //  4-ConvOpen
		paymentTable.setColumnClass(i++, String.class, true);      //  5-Allocated
		paymentTable.setColumnClass(i++, String.class, true);      //  5-Allocated
		paymentTable.setColumnClass(i++, String.class, true);        //  6-org
		paymentTable.setColumnClass(i++, String.class, true);        //  6-org
		paymentTable.setColumnClass(i++, String.class, true);        //  7-org
		paymentTable.setColumnClass(i++, String.class, true);        //  8-org
		paymentTable.setColumnClass(i++, String.class, true);        //  9-org
		paymentTable.setColumnClass(i++, String.class, true);        //  10-org
	//	paymentTable.setColumnClass(i++, Button.class, true);        //  11-org
	//	paymentTable.setColumnClass(i++, Boolean.class, false);        //  12-org
		
	//	paymentTable.setColumnClass(i++, Listbox.class, true);        //  13-org


		//		

		//  Table UI
		//paymentTable.autoSize();
	}
	int C_DocType_ID=0;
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
	int C_Bank_Account_ID=0;
	BigDecimal invPayamt = Env.ZERO;
	int C_bank_ID=0;	

	
	private void payment_isCheck(){
		try{			
			
			if(hm.size()<=0 ) {
				FDialog.error(form.getWindowNo(), form, "Error", "No record found.");
				return;
				
			}
			C_Bank_Account_ID=0;
			invPayamt =Env.ZERO;
			C_bank_ID=0;
			
			boolean isselection= false;

			int pRows = paymentTable.getRowCount();
			ArrayList<Integer> paymentList = new ArrayList<Integer>(pRows);
			
			BigDecimal paymentAppliedAmt = Env.ZERO;
			for (int i = 0; i < pRows; i++)
			{
				//  Payment line is selected
				if (((Boolean)paymentTable.getValueAt(i, 0)).booleanValue())
				{				
					
					System.out.println("row no: "+i);
					
					
					//  Payment variables
					int C_Payment_ID = (Integer)m_paymentIDList.get(i);
					isselection= true;
					
					MPayment pay=new MPayment(Env.getCtx(), C_Payment_ID, null);
					if(hm.containsKey(C_Payment_ID)) {
						Vector info = (Vector)hm.get(C_Payment_ID);
						
						if(m_AD_Org_ID <= 0){
							FDialog.error(form.getWindowNo(), form, "FillMandatory", "Please Enter Organization.");
							return;
						}
						
						int C_BPartner_ID =(Integer) info.get(0);
						Timestamp DateAcct = (Timestamp)info.get(1);
						C_Bank_Account_ID=(Integer) info.get(2);
						String desc = (String) info.get(3);
						invPayamt =(BigDecimal)  info.get(4);
						String tendertype= (String) info.get(5);
						String refno =  (String) info.get(6);
						C_bank_ID= (Integer) info.get(7);
						String branch =(String) info.get(8);
						Timestamp instruDate = (Timestamp)info.get(9);
						
						
						
						if(C_Bank_Account_ID <= 0){
							FDialog.error(form.getWindowNo(), form, "FillMandatory", "Please Enter Bank Account for Payment: "+pay.getDocumentNo());
							return;
						}
						if(C_BPartner_ID<=0) {
							FDialog.error(form.getWindowNo(), form, "FillMandatory", "Select business partner Payment: "+pay.getDocumentNo());
							return;
							
						}
						
						//if(T_BankBranch_ID == 0){
						
						if(branch !=null && !branch.isEmpty() && !branch.isBlank()) {
							
						}else {
							//FDialog.error(form.getWindowNo(), form, "FillMandatory", "Please Enter Branch Payment: "+pay.getDocumentNo());
							//return;
						}
						
						if(C_DocType_ID <= 0){
							//FDialog.error(form.getWindowNo(), form, "FillMandatory", "Please Enter Document Type.");
							//return;
						}
						
						
						/*
						if(billNoField == null || billNoField.getValue().equals("")){
							FDialog.error(form.getWindowNo(), form, "FillMandatory", "Please Enter Scroll No.");
							return;
						}
						*/
						
						if(C_bank_ID <=0) {
							//FDialog.error(form.getWindowNo(), form, "FillMandatory", "Please Select Bank Payment: "+pay.getDocumentNo());
							//return;
							
						}
						
						if(DateAcct ==null) {
							
							FDialog.error(form.getWindowNo(), form, "FillMandatory", "Please Select Payment date for Payment "+pay.getDocumentNo());
							return;
						}

						String isPeriodOpen1= isPeriodOpen(DateAcct);
						if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
						{
							isPeriodOpen1="Period for Payment Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
							FDialog.error(form.getWindowNo(), form, "Error", isPeriodOpen1+"\n"+ "for Payment "+pay.getDocumentNo());
							return ;
						}
						
						
						if( invPayamt.compareTo(Env.ZERO) <= 0){
								FDialog.error(form.getWindowNo(), form, "FillMandatory", "Payment amount must be greater than zero for Payment "+pay.getDocumentNo());
								return;
							
						}
						
						
						
					}
					
					

				}
			}
					
			if(!isselection) {
				FDialog.error(form.getWindowNo(), form, "Error", "No record Selected.");
				return;
			}
			
			
			try {
				FDialog.ask(form.getWindowNo(), form,"Save Confirmation", "Do you want to Save Payment?", new Callback<Boolean>() {
					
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
			MDocType doc=new MDocType(Env.getCtx(),C_DocType_ID,null);
			boolean IsReceipt = false;

			Savepoint sp1=null;
			Boolean isCommit=true;
			String info="";
			String paymentDocNo_str_All=""; 
			String trxName = Trx.createTrxName("CVO");	
			Trx localTrx = Trx.get(trxName, true);	
			localTrx.setDisplayName(getClass().getName()+"_onSave");
			try
			{
				int pRows = paymentTable.getRowCount();
				ArrayList<Integer> paymentList = new ArrayList<Integer>(pRows);
				
				BigDecimal paymentAppliedAmt = Env.ZERO;
				for (int i = 0; i < pRows; i++)
				{
					//  Payment line is selected
					if (((Boolean)paymentTable.getValueAt(i, 0)).booleanValue())
					{				
						
						int loc = (Integer) paymentTable.getValueAt(i, 1);
						//  Payment variables
						int C_Payment_ID = (Integer)m_paymentIDList.get(loc-1);
						
						MPayment pay=new MPayment(Env.getCtx(), C_Payment_ID, localTrx.getTrxName());
						if(hm.containsKey(C_Payment_ID)) {
							
						}
						
						boolean isProcessed=false;
						if(isCommit !=false){
							isProcessed=pay.processIt(pay.DOCACTION_Complete);
							if(isProcessed && isCommit !=false)
							{
								//pay.setDocStatus("CO");
								boolean isInvSave=pay.save();
								if(!isInvSave)
								{
									isCommit=false;
									info=info+"\n<font color=red size=3>Error : Payment  Not Saved.\n";
								}else {
									
									String sql =" select ln.c_allocationhdr_id  "
											+ "  from C_AllocationLine ln"
											+ "	join c_allocationhdr hdr on(ln.c_allocationhdr_id=hdr.c_allocationhdr_id) "
											+ "	  where hdr.docstatus in ('DR') and hdr.isactive='Y' "
											+ " and ln.C_payment_ID = "+pay.get_ID()
											+ "	fetch first row only ";
									int alloc_ID = DB.getSQLValue(localTrx.getTrxName(), sql);
									
									if(alloc_ID > 0) {
										MAllocationHdr alloc = new MAllocationHdr (Env.getCtx(),alloc_ID,localTrx.getTrxName());
										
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
							}
							else{
								isCommit=false;
								info=info+"\n<font color=red size=3>Error : Payment :"+pay.getDocumentNo()+" Not Completed.\n";
							}
							
						}
						
					}
				}
				
				if (isCommit) 
				{
					localTrx.commit();
					info=info+" Payment Document No : "+paymentDocNo_str_All;
					info="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
					//SessionManager.getAppDesktop().closeActiveWindow();					
					FDialog.info(form.getWindowNo(), form,"Payment  saved Successfully.");
					loadBPartner();
				}
				else
				{
					localTrx.rollback();
					FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again. <br>"+info);
					loadBPartner();
				}
				
			}catch(Exception ex)
			{
				try
					{
						///trx.getConnection().rollback(sp1);
						localTrx.rollback();
						FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again. <br>"+info);
						loadBPartner();
					}
					catch(Exception e1)
					{
						//System.out.println("Excep111"+e1.getMessage());
					}
					FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again.");
				
			}
			finally 
			{
				localTrx.close();
			}			
		
		}
		catch (Exception e1) 
		{
			e1.printStackTrace();
			FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again.");
		}
		finally{
				if(trx != null){
					trx.close();
					trx = null;
				}
		   }		
	}
	
	/**
	 *  Check if the accounting period is opened/closed
	 *  
	 */
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}
		
	private void VoidPayment(int C_Payment_ID){

		try
		{
			
			boolean isCommit=true;
			//===============================Save=============================
			//Savepoint sp1=null;
			
			boolean isProcessed=false;
			String trxName = Trx.createTrxName("VoidCVO");	
			Trx localTrx = Trx.get(trxName, true);	
			localTrx.setDisplayName(getClass().getName()+"_onSave");
			
			String info="";
			try
			{
				MPayment pay=new MPayment(Env.getCtx(), C_Payment_ID, localTrx.getTrxName());
				boolean isprocessed = pay.processIt(MPayment.DOCACTION_Void);
				if(isprocessed) {
					if(!pay.save()) {
						
						isCommit=false;
						FDialog.error(form.getWindowNo(), form, "Message", " Record not voided");
						return;

					}else {
						
						//========void allocation
						String sql =" select ln.c_allocationhdr_id  "
								+ "  from C_AllocationLine ln"
								+ "	join c_allocationhdr hdr on(ln.c_allocationhdr_id=hdr.c_allocationhdr_id) "
								+ "	  where hdr.docstatus in ('DR') and hdr.isactive='Y' "
								+ " and ln.C_payment_ID = "+pay.get_ID()
								+ "	fetch first row only ";
						int alloc_ID = DB.getSQLValue(localTrx.getTrxName(), sql);
						
						if(alloc_ID > 0) {
							MAllocationHdr alloc = new MAllocationHdr (Env.getCtx(),alloc_ID,localTrx.getTrxName());
							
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
					FDialog.error(form.getWindowNo(), form, "Message", " Record not voided");
					return;
				}
				
				if (isCommit) 
				{
					localTrx.commit();
					info=info+"Payment  voided Successfully.";
					//SessionManager.getAppDesktop().closeActiveWindow();					
					FDialog.info(form.getWindowNo(), form, info);
					loadBPartner();
				}
				else
				{
					localTrx.rollback();
					FDialog.info(form.getWindowNo(), form, "Payment not voided.Please try Again. <br>"+info);
					loadBPartner();
				}
				
			}catch(Exception ex)
			{
				try
					{
						///trx.getConnection().rollback(sp1);
						localTrx.rollback();
						FDialog.info(form.getWindowNo(), form, "Payment not voided.Please try Again. <br>"+info);
						loadBPartner();
					}
					catch(Exception e1)
					{
						//System.out.println("Excep111"+e1.getMessage());
					}
					FDialog.info(form.getWindowNo(), form, "Payment not voided.Please try Again.");
				
			}
			finally 
			{
				localTrx.close();
			}			
		}
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}	
	}
	int AD_User_ID=0;
	private int getUserActivitiesCount()
	{
		int totalActivity=0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
		ArrayList list = new ArrayList();
		
		String sql =  " SELECT 	count(AD_WF_Activity_ID) as total_activity"			
				+ " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " Left Join C_Order ordr on (tb.tablename = 'C_Order' and ordr.C_Order_ID = a.record_ID)"
				+ " Left Join M_Requisition rq on (tb.tablename = 'M_Requisition' and rq.M_Requisition_ID = a.record_ID)"
				+ " Left Join T_Bill_Checking bl on (tb.tablename = 'T_Bill_Checking' and bl.T_Bill_Checking_ID = a.record_ID)"
				+ " Left Join C_RFQ rf on (tb.tablename = 'C_RfQ' and rf.C_RFQ_ID = a.record_ID)"

				+ " Left Join C_Invoice  inv on (tb.tablename = 'C_Invoice' and inv.C_Invoice_ID = a.record_ID)"

				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID="+AD_Client_ID
				+ " AND (a.AD_User_ID=?) "
				+ " AND (case when tb.tablename = 'C_Order' then ordr.C_Order_ID  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.T_Bill_Checking_ID "
				+ " when tb.tablename = 'C_RfQ' then rf.C_RFQ_ID "

				+ "  when tb.tablename = 'C_Invoice' then inv.C_Invoice_ID " //===Ayesha for C_Payment table
				+ "end) is not null"
				;
		
		//MRole role = MRole.get(Env.getCtx(), Env.getAD_Role_ID(Env.getCtx()));
		//sql = role.addAccessSQL(sql, "a", true, false);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl=0;
		try
		{
			pstmt = DB.prepareStatement (sql, null);
			pstmt.setInt (1, AD_User_ID);

			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				totalActivity=rs.getInt(1);
			}
		}
		catch (Exception e)
		{
			System.out.println(e.getMessage());
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
		

		return totalActivity;
	}	//	loadActivities

	private String getApprovalHistory(int activity_ID){

		MWFActivity activity=new MWFActivity(Env.getCtx(),activity_ID,null);
		//SimpleDateFormat format = DisplayType.getDateFormat(DisplayType.DateTime);
		StringBuffer sb = new StringBuffer();
			
		String sql = " Select  sl || '. '||(case when sendTime is not null then sendTime else null end)"
				+ " ||', '||(case when bp.C_BPartner_ID is null then usr.name else bp.name end)"
				+ " ||' , '||main.status ||' ,' || ( case when  remarks is not null then remarks else ' ---' end)"
				+ " From ("
				+ " Select  record_id,sl,sendTime"
				+ " ,case when approver1 is not null and (newvalue is null or newvalue in ('Y','N') ) then approver1 else approver end as approver_ID"
				+ " ,case when wfstate='CA' then 'Rejected'"
				+ " when wfstate='OS' and newvalue is null then 'Waiting For Approval' "
				+ "  when wfstate='OS' and newvalue is not null and newvalue != 'N' then 'Approved' "
				+ "  when wfstate='CC' and newvalue is not null and newvalue != 'N' then 'Approved' "
				+ " end as status"
				+ " ,case when wfstate='CA' then approveTime"
				+ "  when wfstate='OS' and newvalue is null then null"
				+ " when wfstate='OS' and newvalue is not null and newvalue != 'N' then approveTime"
				+ " when wfstate='CC' and newvalue is not null and newvalue != 'N' then approveTime"
				+ " end as approveTime,remarks"
				+ " From ("
				+ " Select  record_id,eva.ad_wf_eventAudit_id,ROW_NUMBER() over(partition by record_id order by record_id,eva.ad_wf_eventAudit_id ) sl,eva.created as sendTime,eva.updated as approveTime"
				+ " ,eva.AD_User_ID as Approver ,eva.wfstate,eva.newvalue"
				+ " ,(Select  a.AD_User_ID as Approver"
				+ " from     ad_wf_activity a"
				+ " Join AD_WF_Node wnn on (wnn.AD_WF_Node_ID = a.AD_WF_Node_ID)"
				+ " where a.updated = eva.updated and a.ad_table_ID="+activity.getAD_Table_ID()+" and wnn.action='C' and a.record_id="+activity.getRecord_ID()
				+ " ) as approver1 ,eva.textmsg as remarks"
				+ " from    ad_wf_eventAudit eva"
				+ " join ad_user usr on (usr.AD_User_ID = eva.AD_User_ID)"
				+ " join ad_table tb on (tb.ad_table_ID = eva.ad_table_ID)"
				+ " Join AD_WF_Node wn on (wn.AD_WF_Node_ID = eva.AD_WF_Node_ID)"
				+ " where  eva.ad_table_ID="+activity.getAD_Table_ID()+" and wn.action='C'  and record_id="+activity.getRecord_ID()
				+ " order by record_id,eva.ad_wf_eventAudit_id )pp"
				+ " )main"
				+ " join ad_user usr on (usr.AD_User_ID = main.Approver_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_ID)"
				+ " Where  record_id="+activity.getRecord_ID() ;
	
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				sb.append("<p>");
				sb.append(getHTMLpart("b", rs.getString(1)));
				sb.append("</p>");
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally{
				DB.close(rs, pstmt);
				rs=null;
				pstmt= null;			
		}
		return sb.toString();

	}
	
	
	/**
	 * 	Get HTML part
	 *	@param tag HTML tag
	 *	@param content content
	 *	@return <tag>content</tag>
	 */
	private StringBuffer getHTMLpart (String tag, String content)
	{
		StringBuffer sb = new StringBuffer();
		if (content == null || content.length() == 0)
			return sb;
		if (tag != null && tag.length() > 0)
			sb.append("<").append(tag).append(">");
		sb.append(content);
		if (tag != null && tag.length() > 0)
			sb.append("</").append(tag).append(">");
		return sb;
	}	//	getHTMLpart

	private KeyNamePair[] getForward (int user_id,int recorID,MTable tbl)
	{
		String tablename="";;
		String sqlCondition="0";

		if(tbl != null) {
			tablename =tbl.getTableName();
			sqlCondition="(Select C_Doctype_ID from "+tablename+" where "+tablename+"_ID="+recorID+")";
		}
		
		String sql = "";
	
		sql =   " Select distinct usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else bp.name end as supervisor"
				+ " ,case when ds.AD_User_ID = "+user_id+" then 1 else 2 end as sl  "
				+ " from T_DocWiseSupervisor ds"
				+ " join AD_User usr on (usr.AD_User_ID = ds.supervisor_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)"
				+ " where 	C_DocType_ID="+sqlCondition
				//+ " and (ds.AD_User_ID in (Select distinct supervisor_id from  T_DocWiseSupervisor where AD_User_ID = "+user_id+") "
				//+ " or ds.AD_User_ID = "+user_id+")"
				+ " and ds.AD_User_ID = "+user_id+""
				+ " and ds.isActive='Y' "
				;		
		
		return DB.getKeyNamePairs(sql,true);
	}
	

	//===by ayesha
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	String trxName1 = "PrintReport"; 
	public boolean printReport(int Record_ID, String pname, String tname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='"+pname+"' ";
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) 
			{
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);
			}
			rs.close();
			pstmt.close();
			rs=null;
			pstmt=null;
		} catch (SQLException e) {

			try {
				if(rs != null) rs.close();
				if(pstmt != null)  pstmt.close();
				rs=null;
				pstmt=null;
			}
			catch (SQLException e1) {
				
			}
			return false;
		}
		finally {
			try {
				if(rs != null) rs.close();
				if(pstmt != null)  pstmt.close();
				rs=null;
				pstmt=null;
			}
			catch (SQLException e1) {
				
			}
		}
		

		if (m_Name == null) {
			FDialog.error(form.getWindowNo(), form, "Error", pname+" not found");
			return false;

		}

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		if (!ok)
			return false;
		
		//=====================by table
		if(tname.equals("C_Order")){ 
			Boolean okpara = false;
			MPInstancePara para = null;
			if (ok) {
				para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
				para.setParameterName("C_Order_ID");
					para.setP_Number(Record_ID);
					para.setInfo("C_Order_ID");					
					okpara = para.save();
			} else {
				return false;
			}
			if (!okpara)
				return false;
		}
		if(tname.equals("C_RfQ")){ 
			Boolean okpara = false;
			MPInstancePara para = null;
			if (ok) {
				para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
				para.setParameterName("C_RfQ_ID");
					para.setP_Number(Record_ID);
					para.setInfo("C_RfQ_ID");
				

				okpara = para.save();
			} else {
				return false;
			}
			if (!okpara)
				return false;
		}
		if(tname.equals("M_Requisition")){ 						

		}
		
		//========================
		
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		
		if(tname.equals("M_Requisition")   || tname.equals("C_Order") ||  tname.equals("C_RfQResponse")){ 		
			m_pi.setRecord_ID(Record_ID);		
		}

		int ii = Env.getContextAsInt(Env.getCtx(), form.getWindowNo(),
				"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName1), true);
		pp.startProcess(Env.getCtx(), m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init
	
	
	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	
	boolean ismultiselect= false;
	private void move_isCheck() {
		try 
		{
			SimpleDateFormat formatter11 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
		    Date date11 = new Date();  
			String beforeSaveLogMsg1=" Document No : "+docNoField.getValue()+" ; Checking Start ; Approved : "+answer_ID+" ; Time : "+formatter11.format(date11)+" User : "+AD_User_ID;;
		//	writeLogBeforeSave(beforeSaveLogMsg1);
			
			boolean isAllChecked=false;
			String fw_msg="";;
			String fw_name="";
			
			int pRows = paymentTable.getRowCount();
			int cntSelect=0;
			for (int i = 0; i < pRows; i++)
			{
				if (((Boolean)paymentTable.getValueAt(i, 0)).booleanValue())
				{																		
					cntSelect++;
					if(cntSelect > 1) {
						ismultiselect= true;
						break;
					}
				}
			}
			
			if(ismultiselect) {
				for (int i = 0; i < pRows; i++)
				{
					if (((Boolean)paymentTable.getValueAt(i, 0)).booleanValue())
					{				
						int loc = (Integer) paymentTable.getValueAt(i, 1);
						int record_ID = (Integer)m_paymentIDList.get(loc-1);
						
						Vector line = (Vector)m_activity_List.get(i); //mrList
						
						isAllChecked=true;
							
						m_AD_WF_Activity_ID=(Integer)line.get(0);
						int doctype_ID = (Integer)line.get(1);
						int bp_ID = (Integer)line.get(3);
						String docNo = (String)line.get(2);
						BigDecimal amt = (BigDecimal)line.get(5);
						m_activity=new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, null);
						
						if (m_AD_WF_Activity_ID <= 0)
						{
							FDialog.error(form.getWindowNo(), form, "FillMandatory", "No document is selected for giving approval.");
							isEntered = false;
							return;
						}
						
						if(getProcessedDoc(m_AD_WF_Activity_ID) <= 0){
							FDialog.error(form.getWindowNo(), form, "FillMandatory", "Selected document is already processed from another window.Doc No : "+docNo);
							isEntered = false;
							return;
						}
						
						if (answer_ID <= 0)
						{
							FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Select Approve Yes/No"));
							isEntered = false;
							return;
						}
						if (answer_ID == 2)
						{
			    			String textMsg = msgField.getValue();
			    		
			    			if(textMsg == null || textMsg.equals("")){
								FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Message is mandatory if you don't approve."));
								isEntered = false;
								return;
			    			}
						}
						else if (answer_ID == 1){
							if(m_activity.getAD_Table_ID() > 0){
								MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
								if(table.getTableName().equals("T_Bill_Checking")){  						
									if (getApprovalCount(m_activity.getRecord_ID()) == 1)
				        			{
			    						if(forwardTo_ID <= 0){
			    							FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Please Select Forward To as you are the first approver."));
				    						isEntered = false;
			    							return;
			    						} 	        				
				        			}
								}
								
								//=========================period test
								if(table.getTableName().equals("T_Bill_Checking")){  
					    			MBillChecking blchk=new MBillChecking(Env.getCtx(),m_activity.getRecord_ID(),null);
					    			Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
					    			String isPeriodOpen1= isPeriodOpen(DateTrx , MDocType.DOCBASETYPE_ARCreditMemo);
									if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
									{
										isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
										FDialog.error(form.getWindowNo(), form, "Error", isPeriodOpen1
												+" EPR DocNo: "+blchk.getDocumentNo()
												+" \nDate: "+DateTrx);
										isEntered = false;
										return ;
									}
					    			
					    			
								}
								else if(table.getTableName().equals("M_Requisition")){  
									MRequisition blchk=new MRequisition(Env.getCtx(),m_activity.getRecord_ID(),null);
									String isPeriodOpen1= isPeriodOpen(blchk.getDateDoc() , MDocType.DOCBASETYPE_PurchaseRequisition);
									if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
									{
										isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
										FDialog.error(form.getWindowNo(), form, "Error", isPeriodOpen1
												+" EPR DocNo: "+blchk.getDocumentNo()
												+" \nDate: "+blchk.getDateDoc());
										isEntered = false;
										return ;
									}
								}
								else if(table.getTableName().equals("C_Order")){  
									MOrder blchk=new MOrder		(Env.getCtx(),m_activity.getRecord_ID(),null);
									MDocType dt = MDocType.get(Env.getCtx(), blchk.getC_DocTypeTarget_ID());
									String isPeriodOpen1= isPeriodOpen(blchk.getDateAcct() ,dt.getDocBaseType() );
									if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
									{
										isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
										FDialog.error(form.getWindowNo(), form, "Error", isPeriodOpen1
												+" EPR DocNo: "+blchk.getDocumentNo()
												+" \nDate: "+blchk.getDateAcct());
										isEntered = false;
										return ;
									}
								}					
								//======================== must forward
								if(table.getTableName().equals("C_Invoice")){  
					    			MInvoice blchk=new MInvoice(Env.getCtx(),m_activity.getRecord_ID(),null);
					    			String docType= blchk.getC_DocTypeTarget().getName();
					    			if( (docType.equals("AP Invoice (User)") )  && forwardField.getItemCount() >1 &&  forwardTo_ID <= 0) {
										FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), " Please Select Forward To."));
										isEntered = false;
										return;
									}	    				
								}
								//end	
							}
							
						}
						//}
					
						
						
						
						
						
						
						
						
						
						
						
					}
				}
			}else {
				
				
				
			}			
						
			if(isAllChecked == false) {
				if (m_AD_WF_Activity_ID <= 0)
				{
					FDialog.error(form.getWindowNo(), form, "FillMandatory", "No document is selected for giving approval.");
					isEntered = false;
					return;
				}
				
				if(getProcessedDoc(m_AD_WF_Activity_ID) <= 0){
					FDialog.error(form.getWindowNo(), form, "FillMandatory", "Selected document is already processed from another window.");
					isEntered = false;
					return;
				}
				
				if (answer_ID <= 0)
				{
					FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Select Approve Yes/No"));
					isEntered = false;
					return;
				}
				if (answer_ID == 2)
				{
	    			String textMsg = msgField.getValue();
	    		
	    			if(textMsg == null || textMsg.equals("")){
						FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Message is mandatory if you don't approve."));
						isEntered = false;
						return;
	    			}
				}
				else if (answer_ID == 1){
					if(m_activity.getAD_Table_ID() > 0){
						MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
						if(table.getTableName().equals("T_Bill_Checking")){  						
							if (getApprovalCount(m_activity.getRecord_ID()) == 1)
		        			{
	    						if(forwardTo_ID <= 0){
	    							FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Please Select Forward To as you are the first approver."));
		    						isEntered = false;
	    							return;
	    						} 	        				
		        			}
						}
						
						//=========================period test
						if(table.getTableName().equals("T_Bill_Checking")){  
			    			MBillChecking blchk=new MBillChecking(Env.getCtx(),m_activity.getRecord_ID(),null);
			    			Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
			    			String isPeriodOpen1= isPeriodOpen(DateTrx , MDocType.DOCBASETYPE_ARCreditMemo);
							if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
							{
								isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
								FDialog.error(form.getWindowNo(), form, "Error", isPeriodOpen1
										+" EPR DocNo: "+blchk.getDocumentNo()
										+" \nDate: "+DateTrx);
								isEntered = false;
								return ;
							}
			    			
			    			
						}
						else if(table.getTableName().equals("M_Requisition")){  
							MRequisition blchk=new MRequisition(Env.getCtx(),m_activity.getRecord_ID(),null);
							String isPeriodOpen1= isPeriodOpen(blchk.getDateDoc() , MDocType.DOCBASETYPE_PurchaseRequisition);
							if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
							{
								isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
								FDialog.error(form.getWindowNo(), form, "Error", isPeriodOpen1
										+" EPR DocNo: "+blchk.getDocumentNo()
										+" \nDate: "+blchk.getDateDoc());
								isEntered = false;
								return ;
							}
						}
						else if(table.getTableName().equals("C_Order")){  
							MOrder blchk=new MOrder		(Env.getCtx(),m_activity.getRecord_ID(),null);
							MDocType dt = MDocType.get(Env.getCtx(), blchk.getC_DocTypeTarget_ID());
							String isPeriodOpen1= isPeriodOpen(blchk.getDateAcct() ,dt.getDocBaseType() );
							if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
							{
								isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
								FDialog.error(form.getWindowNo(), form, "Error", isPeriodOpen1
										+" EPR DocNo: "+blchk.getDocumentNo()
										+" \nDate: "+blchk.getDateAcct());
								isEntered = false;
								return ;
							}
						}					
						//======================== must forward
						if(table.getTableName().equals("C_Invoice")){  
			    			MInvoice blchk=new MInvoice(Env.getCtx(),m_activity.getRecord_ID(),null);
			    			String docType= blchk.getC_DocTypeTarget().getName();
			    			if( (docType.equals("AP Invoice (User)") )  && forwardField.getItemCount() >1 &&  forwardTo_ID <= 0) {
								FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), " Please Select Forward To."));
								isEntered = false;
								return;
							}	    				
						}
						//end						
					} 
				}
				

				if(m_activity.getAD_Table_ID() > 0){
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					if(table.getTableName().equals("T_Bill_Checking")){  

						MBillChecking blchk=new MBillChecking(Env.getCtx(),m_activity.getRecord_ID(),null);
						DecimalFormat df = new DecimalFormat("#,###");
						String net_payable="BDT " +df.format(blchk.getnet_payable().setScale(0,BigDecimal.ROUND_HALF_UP));
						if(forwardTo_ID  > 0){								
							MUser fwusr=new MUser(Env.getCtx(),forwardTo_ID,null);
							fw_name=fwusr.getName();
							if(fwusr.getC_BPartner_ID() > 0){
								MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
								fw_name=fw_bp.getName();
							}
						}
						if (answer_ID == 1){
							if(forwardTo_ID  > 0){
									
								fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
										+" will be forwarded to <font color=blue size=3><b> "+fw_name+"</b> </font> for approval." ;
							}
							else{
								if(blchk.getBill_Payment_Type().equals("Invoice Financing"))
									fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
										+" will be approved and send to Finance for payment process." ;
								else
									fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
											+" will be approved and send to Treasury for payment process." ;
							}
						}
						else{
							MUser fwusr=new MUser(Env.getCtx(),blchk.getChecked_By_ID(),null);
							fw_name=fwusr.getName();
							if(fwusr.getC_BPartner_ID() > 0){
								MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
								fw_name=fw_bp.getName();
							}
							fw_msg="This Bill ( Number : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
									+" will be send to <font color=red size=3><b> "+fw_name+" </b> </font> for checking again." ;
						}
					}										
				}
			}
			
			
			
			//
			
			//==================Added by ayesha 
			if(forwardTo_ID <= 0){								
				fw_msg="<font color=red size=3><b> N.B. These Document will be Completed. There will be no further way to forward. </b> </font>" ;
			}
			//end
			
			try {
				boolean saveAll=isAllChecked;
				FDialog.ask(form.getWindowNo(), form," Do you want to save ?</br>  "+fw_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{

								SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
							    Date date1 = new Date();  
								String beforeSaveLogMsg=" Document No : "+docNoField.getValue()+" ; Save : Yes ; Approved : "+answer_ID+" ; Time : "+formatter1.format(date1)+" User : "+AD_User_ID;;
							//	writeLogBeforeSave(beforeSaveLogMsg);
								
								try {
									if(saveAll == false) {
										cmd_save();
									}
									else {
										cmd_saveAll();
									}
									clearAll();
									
								} catch (Exception e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
								isEntered = false;
							
							}
							else{
								SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
							    Date date1 = new Date();  
								String beforeSaveLogMsg=" Document No : "+docNoField.getValue()+" ; Save : Cancel ; Approved : "+answer_ID+" ; Time : "+formatter1.format(date1)+" User : "+AD_User_ID;;
								//writeLogBeforeSave(beforeSaveLogMsg);
								isEntered = false;
							}
					}

					
					
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
			

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(form.getWindowNo(), form, "Error",""+e1.getMessage());
			isEntered = false;
			confirmPanel.setEnabled("Ok", true);
		}
	}	
	
	private void clearAll() {
		m_AD_WF_Activity_ID = 0;
		m_activity= null;
		docTypeField.setValue("");
		docNoField.setValue("");
		forwardField.setValue(null);
		forwardField.setEnabled(false);
		forwardTo_ID=0;
		msgField.setValue(null);
		fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
		answer_ID =0 ;
		answerField.setValue(null);		
	}
	
	private String info = "";

	private void cmd_save() {
		try
		{
			
			if (m_AD_WF_Activity_ID <= 0)
			{
				FDialog.error(form.getWindowNo(), form, "FillMandatory", "No document is selected for giving approval.");
				isEntered = false;
				return;
			}
			
			if(getProcessedDoc(m_AD_WF_Activity_ID) <= 0){
				FDialog.error(form.getWindowNo(), form, "FillMandatory", "Selected document is already processed from another window.");
				isEntered = false;
				return;
			}
			
			if (answer_ID <= 0)
			{
				FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Select Approve Yes/No"));
				isEntered = false;
				return;
			}
			if (answer_ID == 2)
			{
    			String textMsg = msgField.getValue();
    		
    			if(textMsg == null || textMsg.equals("")){
					FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Message is mandatory if you don't approve."));
					isEntered = false;
					return;
    			}
			}
			else if (answer_ID == 1){
				if(m_activity.getAD_Table_ID() > 0){
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					if(table.getTableName().equals("T_Bill_Checking")){  						
						if (getApprovalCount(m_activity.getRecord_ID()) == 1)
	        			{
    						if(forwardTo_ID <= 0){
    							FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Please Select Forward To as you are the first approver."));
	    						isEntered = false;
    							return;
    						} 	        				
	        			}
					}
				} 
			}
			
			String fw_msg="";;
			String fw_name="";
			if(m_activity.getAD_Table_ID() > 0){
				MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
				if(table.getTableName().equals("T_Bill_Checking")){  

					MBillChecking blchk=new MBillChecking(Env.getCtx(),m_activity.getRecord_ID(),null);
					DecimalFormat df = new DecimalFormat("#,###");
					String net_payable="BDT " +df.format(blchk.getnet_payable().setScale(0,BigDecimal.ROUND_HALF_UP));
					if(forwardTo_ID  > 0){								
						MUser fwusr=new MUser(Env.getCtx(),forwardTo_ID,null);
						fw_name=fwusr.getName();
						if(fwusr.getC_BPartner_ID() > 0){
							MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
							fw_name=fw_bp.getName();
						}
					}
					if (answer_ID == 1){
						if(forwardTo_ID  > 0){
								
							fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
									+" will be forwarded to <font color=blue size=3><b> "+fw_name+"</b> </font> for approval." ;
						}
						else{
							if(blchk.getBill_Payment_Type().equals("Invoice Financing"))
								fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
									+" will be approved and send to Finance for payment process." ;
							else
								fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
										+" will be approved and send to Treasury for payment process." ;
						}
					}
					else{
						MUser fwusr=new MUser(Env.getCtx(),blchk.getChecked_By_ID(),null);
						fw_name=fwusr.getName();
						if(fwusr.getC_BPartner_ID() > 0){
							MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
							fw_name=fw_bp.getName();
						}
						fw_msg="This Bill ( Number : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
								+" will be send to <font color=red size=3><b> "+fw_name+" </b> </font> for checking again." ;
					}
				}
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(form.getWindowNo(), form, "Error",""+e1.getMessage());
			isEntered = false;
			confirmPanel.setEnabled("Ok", true);
		}
		
		//==========End recheking=============
			
		info = "";
		String textMsg = msgField.getValue();
		String docNo = docNoField.getValue();
		String logMsg = "";
			
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			Savepoint sp1=null;
			Boolean iscommit=true;
			//String info="";
			String paymentDocNo_str_All=""; 
			String trxName = Trx.createTrxName("DocApprovalCEO");	
			Trx localTrx = Trx.get(trxName, true);	
			localTrx.setDisplayName(getClass().getName()+"_onSave");
			try
			{
				int pRows = paymentTable.getRowCount();

				MWFActivity mactivity = new MWFActivity(Env.getCtx(),m_AD_WF_Activity_ID,localTrx.getTrxName());
				MWFNode node = mactivity.getNode();
				
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
			    Date date = new Date();  
				logMsg=" Document No : "+docNo+" ; Approved : "+answer_ID+" ; Time : "+formatter.format(date)+" User : "+AD_User_ID;
				
				if(answer_ID == 1 && forwardTo_ID > 0){
					boolean isSave=mactivity.forwardTo(forwardTo_ID, textMsg);
					if(isSave == true){
						if(forwardTo_ID != mactivity.getAD_User_ID()) {
							iscommit = false;
							info=info+" Can not forward for next approval.Document No : "+docNo;	

							logMsg=logMsg+" ;Can not forward.";
						}
						else {
							if(mactivity.getAD_Table_ID() > 0){
								MTable table=new MTable (Env.getCtx(),mactivity.getAD_Table_ID(),localTrx.getTrxName());
								//if(table.getTableName().equals("T_Bill_Checking")){  
					    		//	MBillChecking blchk=new MBillChecking(Env.getCtx(),mactivity.getRecord_ID(),trx.getTrxName());
					    			MUser fwusr=new MUser(Env.getCtx(),forwardTo_ID,localTrx.getTrxName());
									String fw_name=fwusr.getName();
									if(fwusr.getC_BPartner_ID() > 0){
										MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),localTrx.getTrxName());
										fw_name=fw_bp.getName();
									}
									
									info=info+" Forwarded to "+fw_name+" for next approval. ERP Document No : "+docNo;
								//}
							}
						}
					}
					else{
						iscommit = false;
						info="Error. Can not forward for next approval.Document No : "+docNo;

						logMsg=logMsg+" ; Can not forward; forwardTo() return false.";
					}
				}
//				User Choice - Answer
				else if (MWFNode.ACTION_UserChoice.equals(node.getAction()))
				{
					if (m_column == null)
						m_column = node.getColumn();
					//	Do we have an answer?
					int dt = m_column.getAD_Reference_ID();
					
					String value = "N";
					if(answer_ID == 1) value = "Y";
					if(answer_ID == 2) value = "N";
					
					boolean isSave=mactivity.setUserChoice(AD_User_ID, value, dt, textMsg); 

					if(isSave == true){
						if(mactivity.getAD_Table_ID() > 0){
							MTable table=new MTable (Env.getCtx(),mactivity.getAD_Table_ID(),localTrx.getTrxName());
							if(table.getTableName().equals("T_Bill_Checking")){  
				    			MBillChecking blchk=new MBillChecking(Env.getCtx(),mactivity.getRecord_ID(),localTrx.getTrxName());
				    			if("Y".equals(value)){
					    			if(!blchk.getDocStatus().equals(blchk.DOCSTATUS_Completed)){
					    				iscommit=false;
					    				info=info+" <br> Document could not be completed. Please try again. Bill ERP Document No : "+blchk.getDocumentNo()+" , Document Status : "+blchk.getDocStatus();
					    				//=========For Log
					    				MWFProcess process = new MWFProcess(Env.getCtx(),mactivity.getAD_WF_Process_ID(),localTrx.getTrxName());
					    				//System.out.println("testmessage:  "+);
					    				//System.out.println("testmessage:  "+localTrx.getTrxName());

					    				info=info+"\n"+process.getTextMsg()+"\n";
					    				

										logMsg=logMsg+" ; Document could not be completed.";
					    			}
					    			else{
					    				if(blchk.getBill_Payment_Type().equals("Invoice Financing"))
					    					info=info+" Document completed and sent to Finance. Bill ERP Document No : "+blchk.getDocumentNo();
					    				else
					    					info=info+" Document completed and sent to Treasury. Bill ERP Document No : "+blchk.getDocumentNo();

					    			}
				    			}
				    			else{
				    				MUser fwusr=new MUser(Env.getCtx(),blchk.getChecked_By_ID(),localTrx.getTrxName());
									String fw_name=fwusr.getName();
									if(fwusr.getC_BPartner_ID() > 0){
										MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),localTrx.getTrxName());
										fw_name=fw_bp.getName();
									}
									info=info+" <br> Bill Document is rejected and send to "+fw_name+" for checking again.";
				    			}
							}
							else if(table.getTableName().equals("M_Requisition")){  
								MRequisition blchk=new MRequisition(Env.getCtx(),mactivity.getRecord_ID(),localTrx.getTrxName());
				    			if("Y".equals(value)){
					    			if(!blchk.getDocStatus().equals(blchk.DOCSTATUS_Completed)){
					    				iscommit=false;
					    				info=info+" <br> Document could not be completed. Please try again.  ERP Document No : "+blchk.getDocumentNo()+" , Document Status : "+blchk.getDocStatus();
					    				//=========For Log
					    				MWFProcess process = new MWFProcess(Env.getCtx(),mactivity.getAD_WF_Process_ID(),localTrx.getTrxName());
					    				//System.out.println("testmessage:  "+);
					    				//System.out.println("testmessage:  "+localTrx.getTrxName());

					    				info=info+"\n"+process.getTextMsg()+"\n";
					    				

										logMsg=logMsg+" ; Document could not be completed.";
					    			}else{
										info=info+" Approved . Document No : "+docNo;
									}					    			
				    			}
				    			else{
				    				MUser fwusr=new MUser(Env.getCtx(),blchk.getCreatedBy(),localTrx.getTrxName());
									String fw_name=fwusr.getName();
									if(fwusr.getC_BPartner_ID() > 0){
										MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),localTrx.getTrxName());
										fw_name=fw_bp.getName();
									}
									info=info+" <br> Bill Document is rejected and send to "+fw_name+" for checking again.";
				    			}
							}
							else if(table.getTableName().equals("C_Order")){  
								MOrder blchk=new MOrder		(Env.getCtx(),mactivity.getRecord_ID(),localTrx.getTrxName());
				    			if("Y".equals(value)){
					    			if(!blchk.getDocStatus().equals(blchk.DOCSTATUS_Completed)){
					    				iscommit=false;
					    				info=info+" <br> Document could not be completed. Please try again.  ERP Document No : "+blchk.getDocumentNo()+" , Document Status : "+blchk.getDocStatus();
					    				//=========For Log
					    				MWFProcess process = new MWFProcess(Env.getCtx(),mactivity.getAD_WF_Process_ID(),localTrx.getTrxName());
					    				//System.out.println("testmessage:  "+);
					    				//System.out.println("testmessage:  "+localTrx.getTrxName());

					    				info=info+"\n"+process.getTextMsg()+"\n";
					    				

										logMsg=logMsg+" ; Document could not be completed.";
					    			}else{
										info=info+" Approved . Document No : "+docNo;
									}					    			
				    			}
				    			else{
				    				MUser fwusr=new MUser(Env.getCtx(),blchk.getCreatedBy(),localTrx.getTrxName());
									String fw_name=fwusr.getName();
									if(fwusr.getC_BPartner_ID() > 0){
										MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),localTrx.getTrxName());
										fw_name=fw_bp.getName();
									}
									info=info+" <br> Bill Document is rejected and send to "+fw_name+" for checking again.";
				    			}
							}
							/*
							//================ for Purchase order
							else if(table.getTableName().equals("C_Order")) {
								MOrder order=new MOrder(Env.getCtx(),mactivity.getRecord_ID(),localTrx.getTrxName());
								if(!order.getDocStatus().equals(order.DOCSTATUS_Completed)){
				    				iscommit=false;
				    				info=info+" <br> Document could not be completed. Please try again.  Document No : "+order.getDocumentNo()+" , Document Status : "+order.getDocStatus();
				    				//+" "+order.getProcessMsg();
				    				//=========For Log

									logMsg=logMsg+" ; Document could not be completed.";
				    			}else{
									info=info+" Approved . Document No : "+docNo;
								}
							}
							//end
							 
							 */
							else{
								info=info+" Approved . Document No : "+docNo;
							}
						}
					}
					else{
						iscommit = false;
						info="Error. Can not approve.Document No : "+docNo;
						
						//=========For Log
						MWFProcess process = new MWFProcess(Env.getCtx(),mactivity.getAD_WF_Process_ID(),localTrx.getTrxName());
	    				//System.out.println("testmessage:  "+);
	    				//System.out.println("testmessage:  "+localTrx.getTrxName());

	    				info=info+"\n"+process.getTextMsg()+"\n";
	    				
 
						logMsg=logMsg+" ;  Can not approve.";
					}					
				}
				else{
					info="Error. Can not approve .Check the workflow node. Document No : "+docNo;
					iscommit = false;
					//=========For Log
					MWFProcess process = new MWFProcess(Env.getCtx(),mactivity.getAD_WF_Process_ID(),localTrx.getTrxName());
    				//System.out.println("testmessage:  "+);
    				//System.out.println("testmessage:  "+localTrx.getTrxName());

    				info=info+"\n"+process.getTextMsg()+"\n";
    				

					//logMsg=logMsg+" ;  Can not approve.Check the workflow node";
				}
				//	User Action
				/*else
				{
					mactivity.setUserConfirmation(forwardTo_ID, textMsg);
				}*/
				
				if (iscommit) 
				{
					localTrx.commit();
					//info=info+" Payment Document No : "+paymentDocNo_str_All;
					//info="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
					//SessionManager.getAppDesktop().closeActiveWindow();					
					FDialog.info(form.getWindowNo(), form,info);
					loadBPartner();
				}
				else
				{
					localTrx.rollback();
					FDialog.info(form.getWindowNo(), form, info);
					loadBPartner();
				}
				
			}catch(Exception ex)
			{
				try
					{
						///trx.getConnection().rollback(sp1);
						localTrx.rollback();
						FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again. <br>"+info);
						loadBPartner();
					}
					catch(Exception e1)
					{
						//System.out.println("Excep111"+e1.getMessage());
					}
					FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again.");
				
			}
			finally 
			{
				localTrx.close();
			}										
	}
	
	private void cmd_saveAll() {
		try
		{
			try 
			{
			int pRows = paymentTable.getRowCount();

			for (int i = 0; i < pRows; i++)
			{
				//  Payment line is selected
				if (((Boolean)paymentTable.getValueAt(i, 0)).booleanValue())
				{				
					
					int loc = (Integer) paymentTable.getValueAt(i, 1);

					Vector line = (Vector)m_activity_List.get(loc-1); //mrList
					
					m_AD_WF_Activity_ID=(Integer)line.get(0);
					int doctype_ID = (Integer)line.get(1);
					int bp_ID = (Integer)line.get(3);
					String docNo = (String)line.get(2);
					BigDecimal amt = (BigDecimal)line.get(5);
					m_activity=new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, null);
					
					if (m_AD_WF_Activity_ID <= 0)
					{
						FDialog.error(form.getWindowNo(), form, "FillMandatory", "No document is selected for giving approval.");
						isEntered = false;
						return;
					}
					
					if(getProcessedDoc(m_AD_WF_Activity_ID) <= 0){
						FDialog.error(form.getWindowNo(), form, "FillMandatory", "Selected document is already processed from another window.");
						isEntered = false;
						return;
					}
					
					if (answer_ID <= 0)
					{
						FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Select Approve Yes/No"));
						isEntered = false;
						return;
					}
					if (answer_ID == 2)
					{
		    			String textMsg = msgField.getValue();
		    		
		    			if(textMsg == null || textMsg.equals("")){
							FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Message is mandatory if you don't approve."));
							isEntered = false;
							return;
		    			}
					}
					else if (answer_ID == 1){
						if(m_activity.getAD_Table_ID() > 0){
							MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
							if(table.getTableName().equals("T_Bill_Checking")){  						
								if (getApprovalCount(m_activity.getRecord_ID()) == 1)
			        			{
		    						if(forwardTo_ID <= 0){
		    							FDialog.error(form.getWindowNo(), form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Please Select Forward To as you are the first approver."));
			    						isEntered = false;
		    							return;
		    						} 	        				
			        			}
							}
						} 
					}
				}
			}
			} catch (Exception e1) {
				e1.printStackTrace();
				FDialog.error(form.getWindowNo(), form, "Error",""+e1.getMessage());
				isEntered = false;
				confirmPanel.setEnabled("Ok", true);
			}
			
			Boolean iscommit=true;
			info = "";
			
			String textMsg = msgField.getValue();
			//String docNo = docNoField.getValue();
			String logMsg = "";
			
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			Savepoint sp1=null;
			//String info="";
			String paymentDocNo_str_All=""; 
			String trxName = Trx.createTrxName("DocApprovalCEO");	
			Trx localTrx = Trx.get(trxName, true);	
			localTrx.setDisplayName(getClass().getName()+"_onSave");
			try
			{
				int pRows = paymentTable.getRowCount();

				for (int i = 0; i < pRows; i++)
				{
					//  Payment line is selected
					if (((Boolean)paymentTable.getValueAt(i, 0)).booleanValue())
					{				
						
						int loc = (Integer) paymentTable.getValueAt(i, 1);

						Vector line = (Vector)m_activity_List.get(loc-1); //mrList
						
						m_AD_WF_Activity_ID=(Integer)line.get(0);
						int doctype_ID = (Integer)line.get(1);
						int bp_ID = (Integer)line.get(3);
						String docNo = (String)line.get(2);
						BigDecimal amt = (BigDecimal)line.get(5);
						//m_activity=new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, null);
						
						MWFActivity mactivity = new MWFActivity(Env.getCtx(),m_AD_WF_Activity_ID,localTrx.getTrxName());
						MWFNode node = mactivity.getNode();
						
						SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
					    Date date = new Date();  
						logMsg=" Document No : "+docNo+" ; Approved : "+answer_ID+" ; Time : "+formatter.format(date)+" User : "+AD_User_ID;
						
						if(answer_ID == 1 && forwardTo_ID > 0){
							boolean isSave=mactivity.forwardTo(forwardTo_ID, textMsg);
							if(isSave == true){
								if(forwardTo_ID != mactivity.getAD_User_ID()) {
									iscommit = false;
									info=info+" Can not forward for next approval.Document No : "+docNo;	

									logMsg=logMsg+" ;Can not forward.";
								}
								else {
									if(mactivity.getAD_Table_ID() > 0){
										MTable table=new MTable (Env.getCtx(),mactivity.getAD_Table_ID(),localTrx.getTrxName());
										//if(table.getTableName().equals("T_Bill_Checking")){  
							    		//	MBillChecking blchk=new MBillChecking(Env.getCtx(),mactivity.getRecord_ID(),trx.getTrxName());
							    			MUser fwusr=new MUser(Env.getCtx(),forwardTo_ID,localTrx.getTrxName());
											String fw_name=fwusr.getName();
											if(fwusr.getC_BPartner_ID() > 0){
												MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),localTrx.getTrxName());
												fw_name=fw_bp.getName();
											}
											
											info=info+" Forwarded to "+fw_name+" for next approval. ERP Document No : "+docNo;
										//}
									}
								}
							}
							else{
								iscommit = false;
								info="Error. Can not forward for next approval.Document No : "+docNo;

								logMsg=logMsg+" ; Can not forward; forwardTo() return false.";
							}
						}
//						User Choice - Answer
						else if (MWFNode.ACTION_UserChoice.equals(node.getAction()))
						{
							if (m_column == null)
								m_column = node.getColumn();
							//	Do we have an answer?
							int dt = m_column.getAD_Reference_ID();
							
							String value = "N";
							if(answer_ID == 1) value = "Y";
							if(answer_ID == 2) value = "N";
							
							boolean isSave=mactivity.setUserChoice(AD_User_ID, value, dt, textMsg); 

							if(isSave == true){
								if(mactivity.getAD_Table_ID() > 0){
									MTable table=new MTable (Env.getCtx(),mactivity.getAD_Table_ID(),localTrx.getTrxName());
									if(table.getTableName().equals("T_Bill_Checking")){  
						    			MBillChecking blchk=new MBillChecking(Env.getCtx(),mactivity.getRecord_ID(),localTrx.getTrxName());
						    			if("Y".equals(value)){
							    			if(!blchk.getDocStatus().equals(blchk.DOCSTATUS_Completed)){
							    				iscommit=false;
							    				info=info+" <br> Document could not be completed. Please try again. Bill ERP Document No : "+blchk.getDocumentNo()+" , Document Status : "+blchk.getDocStatus();
							    				//=========For Log
							    				MWFProcess process = new MWFProcess(Env.getCtx(),mactivity.getAD_WF_Process_ID(),localTrx.getTrxName());
							    				//System.out.println("testmessage:  "+);
							    				//System.out.println("testmessage:  "+localTrx.getTrxName());

							    				info=info+"\n"+process.getTextMsg()+"\n";
							    				
												logMsg=logMsg+" ; Document could not be completed.";
							    			}
							    			else{
							    				if(blchk.getBill_Payment_Type().equals("Invoice Financing"))
							    					info=info+" Document completed and sent to Finance. Bill ERP Document No : "+blchk.getDocumentNo();
							    				else
							    					info=info+" Document completed and sent to Treasury. Bill ERP Document No : "+blchk.getDocumentNo();

							    			}
						    			}
						    			else{
						    				MUser fwusr=new MUser(Env.getCtx(),blchk.getChecked_By_ID(),localTrx.getTrxName());
											String fw_name=fwusr.getName();
											if(fwusr.getC_BPartner_ID() > 0){
												MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),localTrx.getTrxName());
												fw_name=fw_bp.getName();
											}
											info=info+" <br> Bill Document is rejected and send to "+fw_name+" for checking again.";
						    			}
									}else if(table.getTableName().equals("M_Requisition")){  
										MRequisition blchk=new MRequisition(Env.getCtx(),mactivity.getRecord_ID(),localTrx.getTrxName());
						    			if("Y".equals(value)){
							    			if(!blchk.getDocStatus().equals(blchk.DOCSTATUS_Completed)){
							    				iscommit=false;
							    				info=info+" <br> Document could not be completed. Please try again.  ERP Document No : "+blchk.getDocumentNo()+" , Document Status : "+blchk.getDocStatus();
							    				//=========For Log
							    				MWFProcess process = new MWFProcess(Env.getCtx(),mactivity.getAD_WF_Process_ID(),localTrx.getTrxName());
							    				//System.out.println("testmessage:  "+);
							    				//System.out.println("testmessage:  "+localTrx.getTrxName());

							    				info=info+"\n"+process.getTextMsg()+"\n";
							    				

												logMsg=logMsg+" ; Document could not be completed.";
							    			}else{
												info=info+" Approved . Document No : "+docNo;
											}					    			
						    			}
						    			else{
						    				MUser fwusr=new MUser(Env.getCtx(),blchk.getCreatedBy(),localTrx.getTrxName());
											String fw_name=fwusr.getName();
											if(fwusr.getC_BPartner_ID() > 0){
												MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),localTrx.getTrxName());
												fw_name=fw_bp.getName();
											}
											info=info+" <br> Bill Document is rejected and send to "+fw_name+" for checking again.";
						    			}
									}
									else if(table.getTableName().equals("C_Order")){  
										MOrder blchk=new MOrder		(Env.getCtx(),mactivity.getRecord_ID(),localTrx.getTrxName());
						    			if("Y".equals(value)){
							    			if(!blchk.getDocStatus().equals(blchk.DOCSTATUS_Completed)){
							    				iscommit=false;
							    				info=info+" <br> Document could not be completed. Please try again.  ERP Document No : "+blchk.getDocumentNo()+" , Document Status : "+blchk.getDocStatus();
							    				//=========For Log
							    				MWFProcess process = new MWFProcess(Env.getCtx(),mactivity.getAD_WF_Process_ID(),localTrx.getTrxName());
							    				//System.out.println("testmessage:  "+);
							    				//System.out.println("testmessage:  "+localTrx.getTrxName());

							    				info=info+"\n"+process.getTextMsg()+"\n";
							    				

												logMsg=logMsg+" ; Document could not be completed.";
							    			}else{
												info=info+" Approved . Document No : "+docNo;
											}					    			
						    			}
						    			else{
						    				MUser fwusr=new MUser(Env.getCtx(),blchk.getCreatedBy(),localTrx.getTrxName());
											String fw_name=fwusr.getName();
											if(fwusr.getC_BPartner_ID() > 0){
												MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),localTrx.getTrxName());
												fw_name=fw_bp.getName();
											}
											info=info+" <br> Bill Document is rejected and send to "+fw_name+" for checking again.";
						    			}
									}
									
									else{
										info=info+" Approved . Document No : "+docNo;
									}
								}
							}
							else{
								iscommit = false;
								info="Error. Can not approve.Document No : "+docNo;
								
								//=========For Log
								MWFProcess process = new MWFProcess(Env.getCtx(),mactivity.getAD_WF_Process_ID(),localTrx.getTrxName());
			    				//System.out.println("testmessage:  "+);
			    				//System.out.println("testmessage:  "+localTrx.getTrxName());

			    				info=info+"\n"+process.getTextMsg()+"\n";
			    				
		 
								logMsg=logMsg+" ;  Can not approve.";
							}					
						}
						else{
							info="Error. Can not approve .Check the workflow node. Document No : "+docNo;
							iscommit = false;
							//=========For Log
							MWFProcess process = new MWFProcess(Env.getCtx(),mactivity.getAD_WF_Process_ID(),localTrx.getTrxName());
		    				//System.out.println("testmessage:  "+);
		    				//System.out.println("testmessage:  "+localTrx.getTrxName());

		    				info=info+"\n"+process.getTextMsg()+"\n";
		    				

							logMsg=logMsg+" ;  Can not approve.Check the workflow node";
						}					
						
					}
				}
				
				if (iscommit) 
				{
					localTrx.commit();
					//info=info+" Payment Document No : "+paymentDocNo_str_All;
					//info="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
					//SessionManager.getAppDesktop().closeActiveWindow();					
					FDialog.info(form.getWindowNo(), form, info);
					loadBPartner();
				}
				else
				{
					localTrx.rollback();
					FDialog.info(form.getWindowNo(), form, info);
					loadBPartner();
				}
				
			}catch(Exception ex)
			{
				try
					{
						///trx.getConnection().rollback(sp1);
						localTrx.rollback();
						FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again. <br>"+info);
						loadBPartner();
					}
					catch(Exception e1)
					{
						//System.out.println("Excep111"+e1.getMessage());
					}
					FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again.");
				
			}
			finally 
			{
				localTrx.close();
			}			
		
		}
		catch (Exception e1) 
		{
			e1.printStackTrace();
			FDialog.info(form.getWindowNo(), form, "Payment not saved.Please try Again.");
		}
		finally{
			if(trx != null){
				trx.close();
				trx = null;
			}
		}	
		
	}
	
	
	private String isPeriodOpen( Timestamp DateTrx, String DocBaseType ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, DocBaseType))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}
	
	
	private int getProcessedDoc (int record_ID)
	{

		int existrecordID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
					
		String sql = "";

		sql =   " Select a.AD_WF_Activity_ID "
				+ " From AD_WF_Activity a"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID="+AD_Client_ID+" AND a.AD_User_ID="+ AD_User_ID
				+" and a.AD_WF_Activity_ID = "+record_ID
				;	

		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				existrecordID = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
			pstmt = null;
			rs = null;
		} catch (Exception e) {
			//log.log(Level.SEVERE, sql, e);
		}
		finally{
			try{
				if(rs!=null) rs.close();
				if(pstmt != null) pstmt.close();
				pstmt = null;
				rs = null;
			}
			catch (Exception e) {
				//log.log(Level.SEVERE, sql, e);
			}
		}
		return existrecordID;
	}

	private int getApprovalCount (int record_ID)
	{
		int sl_no=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
					
		String sql = "";

		sql =   " Select count(record_id) sl"
				+ " from ad_wf_eventAudit eva"
				+ " Join AD_WF_Node wn on (wn.AD_WF_Node_ID = eva.AD_WF_Node_ID)"
				+ " where  eva.ad_table_id in (select ad_table_id from ad_table t where tablename='T_Bill_Checking') "
				+ " and record_id= "+record_ID+" and wn.action='C' "
				;	

		try {
			pstmt = DB.prepareStatement(sql,null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				sl_no = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
			pstmt = null;
			rs = null;
		} catch (Exception e) {
			//log.log(Level.SEVERE, sql, e);
		}
		finally{
			try{
				if(rs!=null) rs.close();
				if(pstmt != null) pstmt.close();
				pstmt = null;
				rs = null;
			}
			catch (Exception e) {
				//log.log(Level.SEVERE, sql, e);
			}
		}
		return sl_no;
	}
	
	
}   //  VAllocation