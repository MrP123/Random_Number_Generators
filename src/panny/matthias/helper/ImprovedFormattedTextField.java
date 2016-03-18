package panny.matthias.helper;

import java.awt.Color;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.text.AttributedCharacterIterator;
import java.text.FieldPosition;
import java.text.Format;
import java.text.ParseException;
import java.text.ParsePosition;

import javax.swing.JFormattedTextField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class ImprovedFormattedTextField extends JFormattedTextField{
	private static final long serialVersionUID = 1L;

	private static final Color ERROR_BACKGROUND_COLOR = new Color(255, 215, 215);
	private static final Color ERROR_FOREGROUND_COLOR = null;

	private Color backgroundColor, foregroundColor;

	public ImprovedFormattedTextField(Format format){
		super(new ParseAllFormat(format));
		setFocusLostBehavior(JFormattedTextField.COMMIT_OR_REVERT);
		updateBackgroundOnEachUpdate();
		addFocusListener(new MousePositionCorrectorListener());
	}

	public ImprovedFormattedTextField(Format format, Object value){
		this(format);
		setValue(value);
	}

	private void updateBackgroundOnEachUpdate(){
		getDocument().addDocumentListener(new DocumentListener(){
			public void insertUpdate(DocumentEvent e){
				updateBackground();
			}

			public void removeUpdate(DocumentEvent e){
				updateBackground();
			}

			public void changedUpdate(DocumentEvent e){
				updateBackground();
			}
		});
	}

	private void updateBackground(){
		boolean valid = validateContent();
		if(ERROR_BACKGROUND_COLOR != null) setBackground(valid ? backgroundColor : ERROR_BACKGROUND_COLOR);
		if(ERROR_FOREGROUND_COLOR != null) setForeground(valid ? foregroundColor : ERROR_FOREGROUND_COLOR);
	}

	public void updateUI(){
		super.updateUI();
		backgroundColor = getBackground();
		foregroundColor = getForeground();
	}

	private boolean validateContent(){
		AbstractFormatter formatter = getFormatter();

		if(getText().equals("Random")) return true;

		if(formatter != null){
			try{
				formatter.stringToValue(getText());
				return true;
			}catch(ParseException e){
				return false;
			}
		}
		return true;
	}

	public void setValue(Object value){
		boolean validValue = true;

		try{
			AbstractFormatter formatter = getFormatter();
			if(formatter != null){
				formatter.valueToString(value);
			}
		}catch(ParseException e){
			validValue = false;
			updateBackground();
		}

		if(validValue){
			int oldCaretPos = getCaretPosition();
			super.setValue(value);
			setCaretPosition(Math.min(oldCaretPos, getText().length()));
		}
	}

	protected boolean processKeyBinding(KeyStroke ks, KeyEvent e, int condition, boolean pressed){
		if(validateContent()) return super.processKeyBinding(ks, e, condition, pressed) && ks != KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0);
		else return super.processKeyBinding(ks, e, condition, pressed);
	}

	private static class MousePositionCorrectorListener extends FocusAdapter{
		public void focusGained(FocusEvent e){
			final JTextField field = (JTextField) e.getSource();
			final int dot = field.getCaret().getDot();
			final int mark = field.getCaret().getMark();
			if(field.isEnabled() && field.isEditable()){
				SwingUtilities.invokeLater(new Runnable(){
					@Override
					public void run(){
						if(dot == mark){
							field.getCaret().setDot(dot);
						}
					}
				});
			}
		}
	}

	private static class ParseAllFormat extends Format{
		private static final long serialVersionUID = 1L;

		private final Format delegate;

		public ParseAllFormat(Format delegate){
			this.delegate = delegate;
		}

		public StringBuffer format(Object obj, StringBuffer toAppendTo, FieldPosition pos){
			return delegate.format(obj, toAppendTo, pos);
		}

		public AttributedCharacterIterator formatToCharacterIterator(Object obj){
			return delegate.formatToCharacterIterator(obj);
		}

		public Object parseObject(String source, ParsePosition pos){
			int initialIndex = pos.getIndex();
			Object result = delegate.parseObject(source, pos);
			if(result != null && pos.getIndex() < source.length()){
				int errorIndex = pos.getIndex();
				pos.setIndex(initialIndex);
				pos.setErrorIndex(errorIndex);
				return null;
			}
			return result;
		}

		public Object parseObject(String source) throws ParseException{
			return super.parseObject(source);
		}

	}
}