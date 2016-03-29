package panny.matthias.main;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import panny.matthias.generators.CMWC;
import panny.matthias.generators.DoomRNG;
import panny.matthias.generators.LinearCongruentialGenerator;
import panny.matthias.generators.MSG;
import panny.matthias.generators.MersenneTwister;
import panny.matthias.generators.XORShift;
import panny.matthias.helper.ImprovedFormattedTextField;
import panny.matthias.helper.Reference;
import panny.matthias.helper.TextConstants;

public class RNG_Tester{

	private JFrame frame;
	private JPanel prngCards;
	private JPanel propertiesCards;

	private Random prng;
	private List<Object> values;

	private int currentAmount;
	private String currentGenName;
	private String currentGenType;

	public static void main(String[] args){
		EventQueue.invokeLater(new Runnable(){
			public void run(){
				try{
					RNG_Tester window = new RNG_Tester();
					window.frame.setVisible(true);
				}catch(Exception e){
					e.printStackTrace();
				}
			}
		});
	}

	public RNG_Tester(){
		initialize();
		setDefaults();
	}

	/**
	 * Initializes the Frame and all the GUI elements that do not change
	 */
	private void initialize(){
		frame = new JFrame();
		frame.setBounds(Reference.FRAME_POSITION);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[] { 784, 0 };
		gridBagLayout.rowHeights = new int[] { 412, 0 };
		gridBagLayout.columnWeights = new double[] { 1.0, Double.MIN_VALUE };
		gridBagLayout.rowWeights = new double[] { 1.0, Double.MIN_VALUE };
		frame.getContentPane().setLayout(gridBagLayout);

		JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		GridBagConstraints gbc_tabbedPane = new GridBagConstraints();
		gbc_tabbedPane.fill = GridBagConstraints.BOTH;
		gbc_tabbedPane.gridx = 0;
		gbc_tabbedPane.gridy = 0;
		frame.getContentPane().add(tabbedPane, gbc_tabbedPane);

		JPanel prngPane = new JPanel();
		tabbedPane.addTab(TextConstants.PRNG_TAB_NAME, null, prngPane, null);
		tabbedPane.setEnabledAt(0, true);
		prngPane.setLayout(new BorderLayout(0, 0));

		prngCards = new JPanel();
		prngPane.add(prngCards, BorderLayout.CENTER);
		prngCards.setLayout(new CardLayout(0, 0));

		initGenerators();

		JPanel comboPane = new JPanel();
		prngPane.add(comboPane, BorderLayout.NORTH);

		@SuppressWarnings({ "unchecked", "rawtypes" })
		JComboBox comboBox = new JComboBox(Reference.GENERATORS);
		comboBox.addItemListener(new ItemListener(){
			public void itemStateChanged(ItemEvent e){
				//generators
				CardLayout cl = (CardLayout) (prngCards.getLayout());
				currentGenName = (String) e.getItem();
				cl.show(prngCards, currentGenName);

				//properties
				cl = (CardLayout) (propertiesCards.getLayout());
				cl.show(propertiesCards, (String) e.getItem());

				//change type of prng
				prng = Reference.RNG_NAME_MAP.get(currentGenName);
				addDefaultValues(Reference.RNG_DEFAULTS_MAP.get(currentGenName));
			}
		});
		((JLabel) comboBox.getRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
		comboBox.setBorder(new EmptyBorder(5, 5, 5, 5));
		comboPane.setLayout(new BorderLayout(0, 0));
		comboPane.add(comboBox);

		JPanel propertiesPanel = new JPanel();
		tabbedPane.addTab(TextConstants.PROPERTIES_TAB_NAME, null, propertiesPanel, null);
		tabbedPane.setEnabledAt(1, true);
		propertiesPanel.setLayout(new CardLayout(0, 0));

		propertiesCards = new JPanel();
		propertiesPanel.add(propertiesCards, BorderLayout.CENTER);
		propertiesCards.setLayout(new CardLayout(0, 0));

		initProperties();
	}

	//GUI initialization for all the different generators; code mostly generated with the Eclipse WindowBuilder plugin
	private void initLCG(){
		JPanel lcgCard = new JPanel();
		prngCards.add(lcgCard, "Linear Congruential Generator");
		GridBagLayout gbl_lcgCard = new GridBagLayout();
		gbl_lcgCard.columnWidths = new int[] { 80, 106, 80, 80, 80, 341, 0 };
		gbl_lcgCard.rowHeights = new int[] { 0, 24, 0, 0, 257, 0 };
		gbl_lcgCard.columnWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_lcgCard.rowWeights = new double[] { 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE };
		lcgCard.setLayout(gbl_lcgCard);

		JLabel lbl_amount = new JLabel(TextConstants.AMOUNT);
		GridBagConstraints gbc_lbl_amount = new GridBagConstraints();
		gbc_lbl_amount.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_amount.gridx = 0;
		gbc_lbl_amount.gridy = 1;
		lcgCard.add(lbl_amount, gbc_lbl_amount);

		JFormattedTextField ftx_amount = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_amount = new GridBagConstraints();
		gbc_ftx_amount.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_amount.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_amount.gridx = 1;
		gbc_ftx_amount.gridy = 1;
		lcgCard.add(ftx_amount, gbc_ftx_amount);
		ftx_amount.setColumns(12);

		@SuppressWarnings({ "rawtypes", "unchecked" })
		JComboBox cb_typeSelector = new JComboBox(Reference.OUTPUT_TYPES);
		cb_typeSelector.addItemListener((e) -> currentGenType = (String) e.getItem());	//using lambda
		cb_typeSelector.setMinimumSize(new Dimension(40, 20));
		GridBagConstraints gbc_cb_typeSelector = new GridBagConstraints();
		gbc_cb_typeSelector.fill = GridBagConstraints.HORIZONTAL;
		gbc_cb_typeSelector.insets = new Insets(0, 0, 5, 5);
		gbc_cb_typeSelector.gridx = 2;
		gbc_cb_typeSelector.gridy = 1;
		lcgCard.add(cb_typeSelector, gbc_cb_typeSelector);

		JTextArea txt_output = new JTextArea();
		txt_output.setEditable(false);
		txt_output.setLineWrap(true);
		JScrollPane scrollPane = new JScrollPane(txt_output, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		GridBagConstraints gbc_txt_scrollPane = new GridBagConstraints();
		gbc_txt_scrollPane.gridheight = 3;
		gbc_txt_scrollPane.gridwidth = 6;
		gbc_txt_scrollPane.fill = GridBagConstraints.BOTH;
		gbc_txt_scrollPane.gridx = 0;
		gbc_txt_scrollPane.gridy = 2;
		lcgCard.add(scrollPane, gbc_txt_scrollPane);

		JButton btn_gen = new JButton(TextConstants.GENERATE);
		btn_gen.addActionListener((e) -> txt_output.setText(generate(ftx_amount)));

		GridBagConstraints gbc_btn_gen = new GridBagConstraints();
		gbc_btn_gen.fill = GridBagConstraints.HORIZONTAL;
		gbc_btn_gen.insets = new Insets(0, 0, 5, 5);
		gbc_btn_gen.gridx = 3;
		gbc_btn_gen.gridy = 1;
		lcgCard.add(btn_gen, gbc_btn_gen);
	}

	private void initMT(){
		JPanel mtCard = new JPanel();
		prngCards.add(mtCard, "Mersenne Twister");
		GridBagLayout gbl_mtCard = new GridBagLayout();
		gbl_mtCard.columnWidths = new int[] { 80, 106, 80, 80, 80, 341, 0 };
		gbl_mtCard.rowHeights = new int[] { 0, 24, 0, 0, 257, 0 };
		gbl_mtCard.columnWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_mtCard.rowWeights = new double[] { 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE };
		mtCard.setLayout(gbl_mtCard);

		JLabel lbl_amount = new JLabel(TextConstants.AMOUNT);
		GridBagConstraints gbc_lbl_amount = new GridBagConstraints();
		gbc_lbl_amount.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_amount.gridx = 0;
		gbc_lbl_amount.gridy = 1;
		mtCard.add(lbl_amount, gbc_lbl_amount);

		JFormattedTextField ftx_amount = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_amount = new GridBagConstraints();
		gbc_ftx_amount.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_amount.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_amount.gridx = 1;
		gbc_ftx_amount.gridy = 1;
		mtCard.add(ftx_amount, gbc_ftx_amount);
		ftx_amount.setColumns(12);

		@SuppressWarnings({ "rawtypes", "unchecked" })
		JComboBox cb_typeSelector = new JComboBox(Reference.OUTPUT_TYPES);
		cb_typeSelector.addItemListener((e) -> currentGenType = (String) e.getItem());
		cb_typeSelector.setMinimumSize(new Dimension(40, 20));
		GridBagConstraints gbc_cb_typeSelector = new GridBagConstraints();
		gbc_cb_typeSelector.fill = GridBagConstraints.HORIZONTAL;
		gbc_cb_typeSelector.insets = new Insets(0, 0, 5, 5);
		gbc_cb_typeSelector.gridx = 2;
		gbc_cb_typeSelector.gridy = 1;
		mtCard.add(cb_typeSelector, gbc_cb_typeSelector);

		JTextArea txt_output = new JTextArea();
		txt_output.setEditable(false);
		txt_output.setLineWrap(true);
		JScrollPane scrollPane = new JScrollPane(txt_output, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		GridBagConstraints gbc_txt_scrollPane = new GridBagConstraints();
		gbc_txt_scrollPane.gridheight = 3;
		gbc_txt_scrollPane.gridwidth = 6;
		gbc_txt_scrollPane.fill = GridBagConstraints.BOTH;
		gbc_txt_scrollPane.gridx = 0;
		gbc_txt_scrollPane.gridy = 2;
		mtCard.add(scrollPane, gbc_txt_scrollPane);

		JButton btn_gen = new JButton(TextConstants.GENERATE);
		btn_gen.addActionListener((e) -> txt_output.setText(generate(ftx_amount)));

		GridBagConstraints gbc_btn_gen = new GridBagConstraints();
		gbc_btn_gen.fill = GridBagConstraints.HORIZONTAL;
		gbc_btn_gen.insets = new Insets(0, 0, 5, 5);
		gbc_btn_gen.gridx = 3;
		gbc_btn_gen.gridy = 1;
		mtCard.add(btn_gen, gbc_btn_gen);
	}

	private void initCMWC(){
		JPanel cmwcCard = new JPanel();
		prngCards.add(cmwcCard, "Complimenatry Multiply With Carry");
		GridBagLayout gbl_cmwcCard = new GridBagLayout();
		gbl_cmwcCard.columnWidths = new int[] { 80, 106, 80, 80, 80, 341, 0 };
		gbl_cmwcCard.rowHeights = new int[] { 0, 24, 0, 0, 257, 0 };
		gbl_cmwcCard.columnWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_cmwcCard.rowWeights = new double[] { 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE };
		cmwcCard.setLayout(gbl_cmwcCard);

		JLabel lbl_amount = new JLabel(TextConstants.AMOUNT);
		GridBagConstraints gbc_lbl_amount = new GridBagConstraints();
		gbc_lbl_amount.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_amount.gridx = 0;
		gbc_lbl_amount.gridy = 1;
		cmwcCard.add(lbl_amount, gbc_lbl_amount);

		JFormattedTextField ftx_amount = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_amount = new GridBagConstraints();
		gbc_ftx_amount.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_amount.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_amount.gridx = 1;
		gbc_ftx_amount.gridy = 1;
		cmwcCard.add(ftx_amount, gbc_ftx_amount);
		ftx_amount.setColumns(12);

		@SuppressWarnings({ "rawtypes", "unchecked" })
		JComboBox cb_typeSelector = new JComboBox(Reference.OUTPUT_TYPES);
		cb_typeSelector.addItemListener((e) -> currentGenType = (String) e.getItem());
		cb_typeSelector.setMinimumSize(new Dimension(40, 20));
		GridBagConstraints gbc_cb_typeSelector = new GridBagConstraints();
		gbc_cb_typeSelector.fill = GridBagConstraints.HORIZONTAL;
		gbc_cb_typeSelector.insets = new Insets(0, 0, 5, 5);
		gbc_cb_typeSelector.gridx = 2;
		gbc_cb_typeSelector.gridy = 1;
		cmwcCard.add(cb_typeSelector, gbc_cb_typeSelector);

		JTextArea txt_output = new JTextArea();
		txt_output.setEditable(false);
		txt_output.setLineWrap(true);
		JScrollPane scrollPane = new JScrollPane(txt_output, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		GridBagConstraints gbc_txt_scrollPane = new GridBagConstraints();
		gbc_txt_scrollPane.gridheight = 3;
		gbc_txt_scrollPane.gridwidth = 6;
		gbc_txt_scrollPane.fill = GridBagConstraints.BOTH;
		gbc_txt_scrollPane.gridx = 0;
		gbc_txt_scrollPane.gridy = 2;
		cmwcCard.add(scrollPane, gbc_txt_scrollPane);

		JButton btn_gen = new JButton(TextConstants.GENERATE);
		btn_gen.addActionListener((e) -> txt_output.setText(generate(ftx_amount)));

		GridBagConstraints gbc_btn_gen = new GridBagConstraints();
		gbc_btn_gen.fill = GridBagConstraints.HORIZONTAL;
		gbc_btn_gen.insets = new Insets(0, 0, 5, 5);
		gbc_btn_gen.gridx = 3;
		gbc_btn_gen.gridy = 1;
		cmwcCard.add(btn_gen, gbc_btn_gen);
	}

	private void initLUT(){
		JPanel lutCard = new JPanel();
		prngCards.add(lutCard, "Lookup-Table");
		GridBagLayout gbl_lutCard = new GridBagLayout();
		gbl_lutCard.columnWidths = new int[] { 80, 106, 80, 80, 80, 341, 0 };
		gbl_lutCard.rowHeights = new int[] { 0, 24, 0, 0, 257, 0 };
		gbl_lutCard.columnWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_lutCard.rowWeights = new double[] { 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE };
		lutCard.setLayout(gbl_lutCard);

		JLabel lbl_amount = new JLabel(TextConstants.AMOUNT);
		GridBagConstraints gbc_lbl_amount = new GridBagConstraints();
		gbc_lbl_amount.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_amount.gridx = 0;
		gbc_lbl_amount.gridy = 1;
		lutCard.add(lbl_amount, gbc_lbl_amount);

		JFormattedTextField ftx_amount = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_amount = new GridBagConstraints();
		gbc_ftx_amount.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_amount.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_amount.gridx = 1;
		gbc_ftx_amount.gridy = 1;
		lutCard.add(ftx_amount, gbc_ftx_amount);
		ftx_amount.setColumns(12);

		JLabel lbl_type = new JLabel(Reference.OUTPUT_TYPES[1], SwingConstants.CENTER);	//int
		lbl_type.setMinimumSize(new Dimension(40, 20));
		GridBagConstraints gbc_lbl_type = new GridBagConstraints();
		gbc_lbl_type.fill = GridBagConstraints.HORIZONTAL;
		gbc_lbl_type.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_type.gridx = 2;
		gbc_lbl_type.gridy = 1;
		lutCard.add(lbl_type, gbc_lbl_type);

		JTextArea txt_output = new JTextArea();
		txt_output.setEditable(false);
		txt_output.setLineWrap(true);
		JScrollPane scrollPane = new JScrollPane(txt_output, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		GridBagConstraints gbc_txt_scrollPane = new GridBagConstraints();
		gbc_txt_scrollPane.gridheight = 3;
		gbc_txt_scrollPane.gridwidth = 6;
		gbc_txt_scrollPane.fill = GridBagConstraints.BOTH;
		gbc_txt_scrollPane.gridx = 0;
		gbc_txt_scrollPane.gridy = 2;
		lutCard.add(scrollPane, gbc_txt_scrollPane);

		JButton btn_gen = new JButton(TextConstants.GENERATE);
		btn_gen.addActionListener((e) -> txt_output.setText(generate(ftx_amount)));

		GridBagConstraints gbc_btn_gen = new GridBagConstraints();
		gbc_btn_gen.fill = GridBagConstraints.HORIZONTAL;
		gbc_btn_gen.insets = new Insets(0, 0, 5, 5);
		gbc_btn_gen.gridx = 3;
		gbc_btn_gen.gridy = 1;
		lutCard.add(btn_gen, gbc_btn_gen);
	}

	private void initMSG(){
		JPanel msgCard = new JPanel();
		prngCards.add(msgCard, "Middle-Square Generator");
		GridBagLayout gbl_msgCard = new GridBagLayout();
		gbl_msgCard.columnWidths = new int[] { 80, 106, 80, 80, 80, 341, 0 };
		gbl_msgCard.rowHeights = new int[] { 0, 24, 0, 0, 257, 0 };
		gbl_msgCard.columnWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_msgCard.rowWeights = new double[] { 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE };
		msgCard.setLayout(gbl_msgCard);

		JLabel lbl_amount = new JLabel(TextConstants.AMOUNT);
		GridBagConstraints gbc_lbl_amount = new GridBagConstraints();
		gbc_lbl_amount.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_amount.gridx = 0;
		gbc_lbl_amount.gridy = 1;
		msgCard.add(lbl_amount, gbc_lbl_amount);

		JFormattedTextField ftx_amount = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_amount = new GridBagConstraints();
		gbc_ftx_amount.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_amount.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_amount.gridx = 1;
		gbc_ftx_amount.gridy = 1;
		msgCard.add(ftx_amount, gbc_ftx_amount);
		ftx_amount.setColumns(12);

		JLabel lbl_type = new JLabel(Reference.OUTPUT_TYPES[2], SwingConstants.CENTER);	//long
		lbl_type.setMinimumSize(new Dimension(40, 20));
		GridBagConstraints gbc_lbl_type = new GridBagConstraints();
		gbc_lbl_type.fill = GridBagConstraints.HORIZONTAL;
		gbc_lbl_type.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_type.gridx = 2;
		gbc_lbl_type.gridy = 1;
		msgCard.add(lbl_type, gbc_lbl_type);

		JTextArea txt_output = new JTextArea();
		txt_output.setEditable(false);
		txt_output.setLineWrap(true);
		JScrollPane scrollPane = new JScrollPane(txt_output, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		GridBagConstraints gbc_txt_scrollPane = new GridBagConstraints();
		gbc_txt_scrollPane.gridheight = 3;
		gbc_txt_scrollPane.gridwidth = 6;
		gbc_txt_scrollPane.fill = GridBagConstraints.BOTH;
		gbc_txt_scrollPane.gridx = 0;
		gbc_txt_scrollPane.gridy = 2;
		msgCard.add(scrollPane, gbc_txt_scrollPane);

		JButton btn_gen = new JButton(TextConstants.GENERATE);
		btn_gen.addActionListener((e) -> txt_output.setText(generate(ftx_amount)));

		GridBagConstraints gbc_btn_gen = new GridBagConstraints();
		gbc_btn_gen.fill = GridBagConstraints.HORIZONTAL;
		gbc_btn_gen.insets = new Insets(0, 0, 5, 5);
		gbc_btn_gen.gridx = 3;
		gbc_btn_gen.gridy = 1;
		msgCard.add(btn_gen, gbc_btn_gen);
	}

	private void initXOR(){
		JPanel xorCard = new JPanel();
		prngCards.add(xorCard, "XOR-Shift");
		GridBagLayout gbl_xorCard = new GridBagLayout();
		gbl_xorCard.columnWidths = new int[] { 80, 106, 80, 80, 80, 341, 0 };
		gbl_xorCard.rowHeights = new int[] { 0, 24, 0, 0, 257, 0 };
		gbl_xorCard.columnWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_xorCard.rowWeights = new double[] { 0.0, 0.0, 0.0, 1.0, 0.0, Double.MIN_VALUE };
		xorCard.setLayout(gbl_xorCard);

		JLabel lbl_amount = new JLabel(TextConstants.AMOUNT);
		GridBagConstraints gbc_lbl_amount = new GridBagConstraints();
		gbc_lbl_amount.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_amount.gridx = 0;
		gbc_lbl_amount.gridy = 1;
		xorCard.add(lbl_amount, gbc_lbl_amount);

		JFormattedTextField ftx_amount = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_amount = new GridBagConstraints();
		gbc_ftx_amount.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_amount.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_amount.gridx = 1;
		gbc_ftx_amount.gridy = 1;
		xorCard.add(ftx_amount, gbc_ftx_amount);
		ftx_amount.setColumns(12);

		@SuppressWarnings({ "rawtypes", "unchecked" })
		JComboBox cb_typeSelector = new JComboBox(Reference.OUTPUT_TYPES);
		cb_typeSelector.addItemListener((e) -> currentGenType = (String) e.getItem());
		cb_typeSelector.setMinimumSize(new Dimension(40, 20));
		GridBagConstraints gbc_cb_typeSelector = new GridBagConstraints();
		gbc_cb_typeSelector.fill = GridBagConstraints.HORIZONTAL;
		gbc_cb_typeSelector.insets = new Insets(0, 0, 5, 5);
		gbc_cb_typeSelector.gridx = 2;
		gbc_cb_typeSelector.gridy = 1;
		xorCard.add(cb_typeSelector, gbc_cb_typeSelector);

		JTextArea txt_output = new JTextArea();
		txt_output.setEditable(false);
		txt_output.setLineWrap(true);
		JScrollPane scrollPane = new JScrollPane(txt_output, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		GridBagConstraints gbc_txt_scrollPane = new GridBagConstraints();
		gbc_txt_scrollPane.gridheight = 3;
		gbc_txt_scrollPane.gridwidth = 6;
		gbc_txt_scrollPane.fill = GridBagConstraints.BOTH;
		gbc_txt_scrollPane.gridx = 0;
		gbc_txt_scrollPane.gridy = 2;
		xorCard.add(scrollPane, gbc_txt_scrollPane);

		JButton btn_gen = new JButton(TextConstants.GENERATE);
		btn_gen.addActionListener((e) -> txt_output.setText(generate(ftx_amount)));

		GridBagConstraints gbc_btn_gen = new GridBagConstraints();
		gbc_btn_gen.fill = GridBagConstraints.HORIZONTAL;
		gbc_btn_gen.insets = new Insets(0, 0, 5, 5);
		gbc_btn_gen.gridx = 3;
		gbc_btn_gen.gridy = 1;
		xorCard.add(btn_gen, gbc_btn_gen);
	}

	/**
	 * Initializes all the different types of generators
	 */
	private void initGenerators(){
		initLCG();
		initMT();
		initCMWC();
		initLUT();
		initMSG();
		initXOR();
	}

	private void initLcgProp(){
		JPanel lcgProp = new JPanel();
		lcgProp.setName("Linear Congruential Generator");

		propertiesCards.add(lcgProp, lcgProp.getName());
		GridBagLayout gbl_lcgProp = new GridBagLayout();
		gbl_lcgProp.columnWidths = new int[] { 80, 154, 80, 0, 80, 341, 0 };
		gbl_lcgProp.rowHeights = new int[] { 24, 24, 24, 24, 24, 0, 0, 0, 0, 0 };
		gbl_lcgProp.columnWeights = new double[] { 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_lcgProp.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		lcgProp.setLayout(gbl_lcgProp);

		//stores all ftx for one properties page
		List<JFormattedTextField> ftxList = new ArrayList<JFormattedTextField>();

		JLabel lbl_mult = new JLabel(TextConstants.MULTIPLIER);
		GridBagConstraints gbc_lbl_mult = new GridBagConstraints();
		gbc_lbl_mult.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_mult.gridx = 0;
		gbc_lbl_mult.gridy = 1;
		lcgProp.add(lbl_mult, gbc_lbl_mult);

		JFormattedTextField ftx_mult = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_mult = new GridBagConstraints();
		gbc_ftx_mult.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_mult.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_mult.gridx = 1;
		gbc_ftx_mult.gridy = 1;
		lcgProp.add(ftx_mult, gbc_ftx_mult);
		ftxList.add(ftx_mult);

		JLabel lbl_inc = new JLabel(TextConstants.INCREMENT);
		GridBagConstraints gbc_lbl_inc = new GridBagConstraints();
		gbc_lbl_inc.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_inc.gridx = 0;
		gbc_lbl_inc.gridy = 2;
		lcgProp.add(lbl_inc, gbc_lbl_inc);

		JFormattedTextField ftx_inc = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_inc = new GridBagConstraints();
		gbc_ftx_inc.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_inc.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_inc.gridx = 1;
		gbc_ftx_inc.gridy = 2;
		lcgProp.add(ftx_inc, gbc_ftx_inc);
		ftxList.add(ftx_inc);

		JLabel lbl_mod = new JLabel(TextConstants.MODULUS);
		GridBagConstraints gbc_lbl_mod = new GridBagConstraints();
		gbc_lbl_mod.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_mod.gridx = 0;
		gbc_lbl_mod.gridy = 3;
		lcgProp.add(lbl_mod, gbc_lbl_mod);

		JFormattedTextField ftx_mod = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_mod = new GridBagConstraints();
		gbc_ftx_mod.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_mod.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_mod.gridx = 1;
		gbc_ftx_mod.gridy = 3;
		lcgProp.add(ftx_mod, gbc_ftx_mod);
		ftxList.add(ftx_mod);

		JLabel lbl_bits = new JLabel(TextConstants.BITS);
		GridBagConstraints gbc_lbl_bits = new GridBagConstraints();
		gbc_lbl_bits.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_bits.gridx = 0;
		gbc_lbl_bits.gridy = 4;
		lcgProp.add(lbl_bits, gbc_lbl_bits);

		JFormattedTextField ftx_bits = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_bits = new GridBagConstraints();
		gbc_ftx_bits.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_bits.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_bits.gridx = 1;
		gbc_ftx_bits.gridy = 4;
		lcgProp.add(ftx_bits, gbc_ftx_bits);
		ftxList.add(ftx_bits);

		JLabel lbl_seed = new JLabel(TextConstants.SEED);
		GridBagConstraints gbc_lbl_seed = new GridBagConstraints();
		gbc_lbl_seed.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_seed.gridx = 0;
		gbc_lbl_seed.gridy = 5;
		lcgProp.add(lbl_seed, gbc_lbl_seed);

		JFormattedTextField ftx_seed = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_seed = new GridBagConstraints();
		gbc_ftx_seed.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_seed.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_seed.gridx = 1;
		gbc_ftx_seed.gridy = 5;
		lcgProp.add(ftx_seed, gbc_ftx_seed);
		ftxList.add(ftx_seed);

		//adding default text
		addDefaultText(Reference.RNG_DEFAULTS_MAP.get(lcgProp.getName()), ftxList);

		JButton btn_apply = new JButton(TextConstants.APPLY);
		btn_apply.addActionListener((e) -> applyValues(ftxList));
		GridBagConstraints gbc_btn_apply = new GridBagConstraints();
		gbc_btn_apply.insets = new Insets(0, 0, 5, 5);
		gbc_btn_apply.gridx = 1;
		gbc_btn_apply.gridy = 6;
		lcgProp.add(btn_apply, gbc_btn_apply);

		JButton btn_reset = new JButton(TextConstants.RESET);
		btn_reset.addActionListener((e) -> resetValues(Reference.RNG_DEFAULTS_MAP.get(lcgProp.getName()), ftxList));
		GridBagConstraints gbc_btn_reset = new GridBagConstraints();
		gbc_btn_reset.insets = new Insets(0, 0, 5, 5);
		gbc_btn_reset.gridx = 2;
		gbc_btn_reset.gridy = 6;
		lcgProp.add(btn_reset, gbc_btn_reset);
	}

	private void initMtProp(){
		JPanel mtProp = new JPanel();
		mtProp.setName("Mersenne Twister");

		propertiesCards.add(mtProp, mtProp.getName());
		GridBagLayout gbl_mtProp = new GridBagLayout();
		gbl_mtProp.columnWidths = new int[] { 80, 154, 80, 0, 80, 341, 0 };
		gbl_mtProp.rowHeights = new int[] { 24, 24, 24, 24, 24, 0, 0, 0, 0, 0 };
		gbl_mtProp.columnWeights = new double[] { 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_mtProp.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		mtProp.setLayout(gbl_mtProp);

		//stores all ftx for one properties page
		List<JFormattedTextField> ftxList = new ArrayList<JFormattedTextField>();

		JLabel lbl_seed = new JLabel(TextConstants.SEED);
		GridBagConstraints gbc_lbl_seed = new GridBagConstraints();
		gbc_lbl_seed.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_seed.gridx = 0;
		gbc_lbl_seed.gridy = 1;
		mtProp.add(lbl_seed, gbc_lbl_seed);

		JFormattedTextField ftx_seed = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_seed = new GridBagConstraints();
		gbc_ftx_seed.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_seed.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_seed.gridx = 1;
		gbc_ftx_seed.gridy = 1;
		mtProp.add(ftx_seed, gbc_ftx_seed);
		ftxList.add(ftx_seed);

		addDefaultText(Reference.RNG_DEFAULTS_MAP.get(mtProp.getName()), ftxList);

		JButton btn_apply = new JButton(TextConstants.APPLY);
		btn_apply.addActionListener((e) -> applyValues(ftxList));
		GridBagConstraints gbc_btn_apply = new GridBagConstraints();
		gbc_btn_apply.insets = new Insets(0, 0, 5, 5);
		gbc_btn_apply.gridx = 1;
		gbc_btn_apply.gridy = 2;
		mtProp.add(btn_apply, gbc_btn_apply);

		JButton btn_reset = new JButton(TextConstants.RESET);
		btn_reset.addActionListener((e) -> resetValues(Reference.RNG_DEFAULTS_MAP.get(mtProp.getName()), ftxList));
		GridBagConstraints gbc_btn_reset = new GridBagConstraints();
		gbc_btn_reset.insets = new Insets(0, 0, 5, 5);
		gbc_btn_reset.gridx = 2;
		gbc_btn_reset.gridy = 2;
		mtProp.add(btn_reset, gbc_btn_reset);
	}

	private void initCmwcProp(){
		JPanel cmwcProp = new JPanel();
		cmwcProp.setName("Complimenatry Multiply With Carry");

		propertiesCards.add(cmwcProp, cmwcProp.getName());
		GridBagLayout gbl_cmwcProp = new GridBagLayout();
		gbl_cmwcProp.columnWidths = new int[] { 80, 154, 80, 0, 80, 341, 0 };
		gbl_cmwcProp.rowHeights = new int[] { 24, 24, 24, 24, 24, 0, 0, 0, 0, 0 };
		gbl_cmwcProp.columnWeights = new double[] { 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_cmwcProp.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		cmwcProp.setLayout(gbl_cmwcProp);

		//stores all ftx for one properties page
		List<JFormattedTextField> ftxList = new ArrayList<JFormattedTextField>();

		JLabel lbl_seed = new JLabel(TextConstants.SEED);
		GridBagConstraints gbc_lbl_seed = new GridBagConstraints();
		gbc_lbl_seed.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_seed.gridx = 0;
		gbc_lbl_seed.gridy = 1;
		cmwcProp.add(lbl_seed, gbc_lbl_seed);

		JFormattedTextField ftx_seed = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_seed = new GridBagConstraints();
		gbc_ftx_seed.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_seed.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_seed.gridx = 1;
		gbc_ftx_seed.gridy = 1;
		cmwcProp.add(ftx_seed, gbc_ftx_seed);
		ftxList.add(ftx_seed);

		JLabel lbl_carry = new JLabel(TextConstants.CARRY);
		GridBagConstraints gbc_lbl_carry = new GridBagConstraints();
		gbc_lbl_carry.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_carry.gridx = 0;
		gbc_lbl_carry.gridy = 2;
		cmwcProp.add(lbl_carry, gbc_lbl_carry);

		JFormattedTextField ftx_carry = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_carry = new GridBagConstraints();
		gbc_ftx_carry.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_carry.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_carry.gridx = 1;
		gbc_ftx_carry.gridy = 2;
		cmwcProp.add(ftx_carry, gbc_ftx_carry);
		ftxList.add(ftx_carry);

		JLabel lbl_seedAmt = new JLabel(TextConstants.SEED_AMOUNT);
		GridBagConstraints gbc_lbl_seedAmt = new GridBagConstraints();
		gbc_lbl_seedAmt.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_seedAmt.gridx = 0;
		gbc_lbl_seedAmt.gridy = 3;
		cmwcProp.add(lbl_seedAmt, gbc_lbl_seedAmt);

		JFormattedTextField ftx_seedAmt = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_seedAmt = new GridBagConstraints();
		gbc_ftx_seedAmt.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_seedAmt.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_seedAmt.gridx = 1;
		gbc_ftx_seedAmt.gridy = 3;
		cmwcProp.add(ftx_seedAmt, gbc_ftx_seedAmt);
		ftxList.add(ftx_seedAmt);

		JLabel lbl_mult = new JLabel(TextConstants.MULTIPLIER);
		GridBagConstraints gbc_lbl_mult = new GridBagConstraints();
		gbc_lbl_mult.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_mult.gridx = 0;
		gbc_lbl_mult.gridy = 4;
		cmwcProp.add(lbl_mult, gbc_lbl_mult);

		JFormattedTextField ftx_mult = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_mult = new GridBagConstraints();
		gbc_ftx_mult.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_mult.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_mult.gridx = 1;
		gbc_ftx_mult.gridy = 4;
		cmwcProp.add(ftx_mult, gbc_ftx_mult);
		ftxList.add(ftx_mult);

		addDefaultText(Reference.RNG_DEFAULTS_MAP.get(cmwcProp.getName()), ftxList);

		JButton btn_apply = new JButton(TextConstants.APPLY);
		btn_apply.addActionListener((e) -> applyValues(ftxList));
		GridBagConstraints gbc_btn_apply = new GridBagConstraints();
		gbc_btn_apply.insets = new Insets(0, 0, 5, 5);
		gbc_btn_apply.gridx = 1;
		gbc_btn_apply.gridy = 5;
		cmwcProp.add(btn_apply, gbc_btn_apply);

		JButton btn_reset = new JButton(TextConstants.RESET);
		btn_reset.addActionListener((e) -> resetValues(Reference.RNG_DEFAULTS_MAP.get(cmwcProp.getName()), ftxList));
		GridBagConstraints gbc_btn_reset = new GridBagConstraints();
		gbc_btn_reset.insets = new Insets(0, 0, 5, 5);
		gbc_btn_reset.gridx = 2;
		gbc_btn_reset.gridy = 5;
		cmwcProp.add(btn_reset, gbc_btn_reset);
	}

	private void initLutProp(){
		JPanel lutProp = new JPanel();
		lutProp.setName("Lookup-Table");

		propertiesCards.add(lutProp, lutProp.getName());
		GridBagLayout gbl_lutProp = new GridBagLayout();
		gbl_lutProp.columnWidths = new int[] { 80, 80, 80, 0, 80, 341, 0 };
		gbl_lutProp.rowHeights = new int[] { 24, 24, 24, 24, 24, 0, 0, 0, 0, 0 };
		gbl_lutProp.columnWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_lutProp.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		lutProp.setLayout(gbl_lutProp);

		JButton btn_reset = new JButton(TextConstants.RESET);
		btn_reset.addActionListener((e) -> resetLUT());
		GridBagConstraints gbc_btn_reset = new GridBagConstraints();
		gbc_btn_reset.insets = new Insets(0, 0, 5, 5);
		gbc_btn_reset.gridx = 1;
		gbc_btn_reset.gridy = 1;
		lutProp.add(btn_reset, gbc_btn_reset);
	}

	private void initMsgProp(){
		JPanel msgProp = new JPanel();
		msgProp.setName("Middle-Square Generator");

		propertiesCards.add(msgProp, msgProp.getName());
		GridBagLayout gbl_msgProp = new GridBagLayout();
		gbl_msgProp.columnWidths = new int[] { 80, 154, 80, 0, 80, 341, 0 };
		gbl_msgProp.rowHeights = new int[] { 24, 24, 24, 24, 24, 0, 0, 0, 0, 0 };
		gbl_msgProp.columnWeights = new double[] { 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_msgProp.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		msgProp.setLayout(gbl_msgProp);

		//stores all ftx for one properties page
		List<JFormattedTextField> ftxList = new ArrayList<JFormattedTextField>();

		JLabel lbl_seed = new JLabel(TextConstants.SEED);
		GridBagConstraints gbc_lbl_mult = new GridBagConstraints();
		gbc_lbl_mult.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_mult.gridx = 0;
		gbc_lbl_mult.gridy = 1;
		msgProp.add(lbl_seed, gbc_lbl_mult);

		JFormattedTextField ftx_seed = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_mult = new GridBagConstraints();
		gbc_ftx_mult.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_mult.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_mult.gridx = 1;
		gbc_ftx_mult.gridy = 1;
		msgProp.add(ftx_seed, gbc_ftx_mult);
		ftxList.add(ftx_seed);

		//default text
		addDefaultText(Reference.RNG_DEFAULTS_MAP.get(msgProp.getName()), ftxList);

		JButton btn_apply = new JButton(TextConstants.APPLY);
		btn_apply.addActionListener((e) -> applyValues(ftxList));
		GridBagConstraints gbc_btn_apply = new GridBagConstraints();
		gbc_btn_apply.insets = new Insets(0, 0, 5, 5);
		gbc_btn_apply.gridx = 1;
		gbc_btn_apply.gridy = 2;
		msgProp.add(btn_apply, gbc_btn_apply);

		JButton btn_reset = new JButton(TextConstants.RESET);
		btn_reset.addActionListener((e) -> resetValues(Reference.RNG_DEFAULTS_MAP.get(msgProp.getName()), ftxList));
		GridBagConstraints gbc_btn_reset = new GridBagConstraints();
		gbc_btn_reset.insets = new Insets(0, 0, 5, 5);
		gbc_btn_reset.gridx = 2;
		gbc_btn_reset.gridy = 2;
		msgProp.add(btn_reset, gbc_btn_reset);
	}

	private void initXorProp(){
		JPanel xorProp = new JPanel();
		xorProp.setName("XOR-Shift");

		propertiesCards.add(xorProp, xorProp.getName());
		GridBagLayout gbl_xorProp = new GridBagLayout();
		gbl_xorProp.columnWidths = new int[] { 80, 154, 80, 0, 80, 341, 0 };
		gbl_xorProp.rowHeights = new int[] { 24, 24, 24, 24, 24, 0, 0, 0, 0, 0 };
		gbl_xorProp.columnWeights = new double[] { 0.0, 1.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		gbl_xorProp.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		xorProp.setLayout(gbl_xorProp);

		//stores all ftx for one properties page
		List<JFormattedTextField> ftxList = new ArrayList<JFormattedTextField>();

		JLabel lbl_seed = new JLabel(TextConstants.SEED);
		GridBagConstraints gbc_lbl_seed = new GridBagConstraints();
		gbc_lbl_seed.insets = new Insets(0, 0, 5, 5);
		gbc_lbl_seed.gridx = 0;
		gbc_lbl_seed.gridy = 1;
		xorProp.add(lbl_seed, gbc_lbl_seed);

		JFormattedTextField ftx_seed = new ImprovedFormattedTextField(NumberFormat.getIntegerInstance());
		GridBagConstraints gbc_ftx_seed = new GridBagConstraints();
		gbc_ftx_seed.insets = new Insets(0, 0, 5, 5);
		gbc_ftx_seed.fill = GridBagConstraints.HORIZONTAL;
		gbc_ftx_seed.gridx = 1;
		gbc_ftx_seed.gridy = 1;
		xorProp.add(ftx_seed, gbc_ftx_seed);
		ftxList.add(ftx_seed);

		addDefaultText(Reference.RNG_DEFAULTS_MAP.get(xorProp.getName()), ftxList);

		JButton btn_apply = new JButton(TextConstants.APPLY);
		btn_apply.addActionListener((e) -> applyValues(ftxList));
		GridBagConstraints gbc_btn_apply = new GridBagConstraints();
		gbc_btn_apply.insets = new Insets(0, 0, 5, 5);
		gbc_btn_apply.gridx = 1;
		gbc_btn_apply.gridy = 2;
		xorProp.add(btn_apply, gbc_btn_apply);

		JButton btn_reset = new JButton(TextConstants.RESET);
		btn_reset.addActionListener((e) -> resetValues(Reference.RNG_DEFAULTS_MAP.get(xorProp.getName()), ftxList));
		GridBagConstraints gbc_btn_reset = new GridBagConstraints();
		gbc_btn_reset.insets = new Insets(0, 0, 5, 5);
		gbc_btn_reset.gridx = 2;
		gbc_btn_reset.gridy = 2;
		xorProp.add(btn_reset, gbc_btn_reset);
	}

	/**
	 * Initializes all the different properties for all the types of generators
	 */
	private void initProperties(){
		initLcgProp();
		initMtProp();
		initCmwcProp();
		initLutProp();
		initMsgProp();
		initXorProp();
	}

	/**
	 * Updates the generator values depending on the values entered on the
	 * properties page
	 */
	private void updateValues(){
		if(Reference.DEBUG) for(Object o : values)
			System.out.println((long) o);

		//LUT doesn't use any parameters
		if(prng instanceof LinearCongruentialGenerator){
			((LinearCongruentialGenerator) prng).setValues((long) values.get(0), (long) values.get(1), (long) values.get(2), (long) values.get(3), (long) values.get(4));
			return;
		}else if(prng instanceof MersenneTwister){
			((MersenneTwister) prng).setValues((long) values.get(0));
			return;
		}else if(prng instanceof CMWC){
			((CMWC) prng).setValues(new long[] { (long) values.get(0) }, (long) values.get(1), (long) values.get(2), (long) values.get(3));
			return;
		}else if(prng instanceof DoomRNG){
			if(((long) values.get(0)) == Reference.SHOULD_CLEAR) ((DoomRNG) prng).clearRandom();
			values.set(0, Reference.SHOULD_NOT_CLEAR);
			return;
		}else if(prng instanceof MSG){
			((MSG) prng).setValues((long) values.get(0));
			return;
		}else if(prng instanceof XORShift){
			((XORShift) prng).setValues((long) values.get(0));
		}
	}

	/**
	 * Handles generation of the random values depending on the selected data
	 * type
	 * 
	 * @return the generated value depending on the selected type
	 */
	private String handleGeneration(){
		//MSG and DoomRNG only have 1 kind of output
		if(prng instanceof MSG) return Long.toString(((MSG) prng).next());
		if(prng instanceof DoomRNG) return Integer.toString(((DoomRNG) prng).next());

		switch(currentGenType){
			case "Boolean":
				return Boolean.toString(prng.nextBoolean());
			case "Int":
				return Integer.toString(prng.nextInt());
			case "Long":
				return Long.toString(prng.nextLong());
			case "Float":
				return Float.toString(prng.nextFloat());
			case "Double":
				return Double.toString(prng.nextDouble());
		}

		return "";
	}

	/**
	 * 
	 * @param JFormattedTextField
	 *            containing the amount of numbers to generate
	 * @return a string with the correct amount of random numbers, each on a new
	 *         line
	 */
	private String generate(JFormattedTextField ftx){
		if(!ftx.getText().equals("")) currentAmount = Integer.valueOf(ftx.getText().replace(".", ""));
		else currentAmount = 0;

		if(Reference.DEBUG) System.out.println(currentGenName + " | " + currentGenType + " | " + currentAmount);
		return generateNumberString(currentAmount);
	}

	/**
	 * 
	 * @param amount
	 *            the amount of values to generate
	 * @return a string containing the generated values each on a new line
	 */
	private String generateNumberString(int amount){
		updateValues();
		StringBuilder sb = new StringBuilder();
		for(int i = 0; i < amount; i++){
			sb.append(handleGeneration()).append("\n");
		}
		return sb.toString();
	}

	/**
	 * Sets all fields to their default values
	 */
	private void setDefaults(){
		prng = Reference.RNG_NAME_MAP.get(Reference.GENERATORS[0]);
		currentGenName = Reference.GENERATORS[0];
		currentGenType = Reference.OUTPUT_TYPES[0];
		currentAmount = 0;

		values = new ArrayList<Object>();
		addDefaultValues(Reference.RNG_DEFAULTS_MAP.get(Reference.GENERATORS[0]));
	}

	private void addDefaultText(long[] defaults, List<JFormattedTextField> ftxList){
		for(int i = 0; i < ftxList.size(); i++){
			JFormattedTextField ftx = ftxList.get(i);

			long value = defaults[i];
			if(value == Reference.IS_RANDOM) ftx.setText(TextConstants.RANDOM);
			else ftx.setText("" + value);
		}
	}

	private void addDefaultValues(long[] defaults){
		clearValues();

		for(long l : defaults){
			if(l == Reference.IS_RANDOM) values.add(System.currentTimeMillis());
			else values.add(l);
		}
	}

	private void resetValues(long[] defaults, List<JFormattedTextField> ftxList){
		clearValues();

		for(int i = 0; i < ftxList.size(); i++){
			JFormattedTextField ftx = ftxList.get(i);

			long value = defaults[i];
			if(value == Reference.IS_RANDOM){
				ftx.setText(TextConstants.RANDOM);
				values.add(System.currentTimeMillis());
			}else{
				ftx.setText("" + value);
				values.add(value);
			}

		}
	}

	private void resetLUT(){
		clearValues();
		addValueWithoutClear(Reference.SHOULD_CLEAR);
	}

	private void addValueWithoutClear(Object obj){
		values.add(obj);
	}

	private void applyValues(List<JFormattedTextField> ftxList){
		clearValues();

		for(JFormattedTextField ftx : ftxList){
			if(ftx.getText().equals(TextConstants.RANDOM)){
				values.add(System.currentTimeMillis());
				continue;
			}
			if(!ftx.getText().equals("")) values.add(Long.valueOf(ftx.getText().replace(".", "")));
		}
	}

	private void clearValues(){
		values.clear();
	}
}
