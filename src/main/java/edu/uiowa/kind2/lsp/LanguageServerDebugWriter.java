package edu.uiowa.kind2.lsp;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.eclipse.lsp4j.MessageParams;
import org.eclipse.lsp4j.MessageType;

/**
 * A PrintWriter that forwards debug messages from the Java API to the VS Code output channel
 * via the language server's logMessage functionality.
 */
public class LanguageServerDebugWriter extends PrintWriter {
  private final Kind2LanguageClient client;
  private final StringBuilder lineBuffer;

  public LanguageServerDebugWriter(Kind2LanguageClient client) {
    super(new StringWriter(), true);
    this.client = client;
    this.lineBuffer = new StringBuilder();
  }

  @Override
  public void write(int c) {
    if (c == '\n') {
      flushLine();
    } else if (c != '\r') {
      lineBuffer.append((char) c);
    }
  }

  @Override
  public void write(char[] buf, int off, int len) {
    for (int i = off; i < off + len; i++) {
      if (buf[i] == '\n') {
        flushLine();
      } else if (buf[i] != '\r') {
        lineBuffer.append(buf[i]);
      }
    }
  }

  @Override
  public void write(String s, int off, int len) {
    String substring = s.substring(off, off + len);
    int newlineIndex;
    while ((newlineIndex = substring.indexOf('\n')) != -1) {
      lineBuffer.append(substring, 0, newlineIndex);
      flushLine();
      substring = substring.substring(newlineIndex + 1);
    }
    lineBuffer.append(substring);
  }

  @Override
  public void println() {
    flushLine();
  }

  @Override
  public void println(String x) {
    if (x != null) {
      lineBuffer.append(x);
    }
    flushLine();
  }

  private void flushLine() {
    if (lineBuffer.length() > 0) {
      String line = lineBuffer.toString().trim();
      if (!line.isEmpty()) {
        // Send debug message to VS Code output channel
        client.logMessage(new MessageParams(MessageType.Log, "[Java API Debug] " + line));
      }
      lineBuffer.setLength(0);
    }
  }

  @Override
  public void flush() {
    flushLine();
    super.flush();
  }

  @Override
  public void close() {
    flushLine();
    super.close();
  }
}

