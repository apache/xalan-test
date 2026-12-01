/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the  "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
// Common Qetest / Xalan testing imports
import org.apache.qetest.Datalet;
import org.apache.qetest.Logger;
import org.apache.qetest.TestletImpl;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Templates;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;

/**
 * XALANJ-2785: xsltc generated a new, ever increasing namespace prefix
 * (ns0, ns1, ns2, ... ns928753, ...) and redeclared the namespace on every
 * element created by xsl:element with a namespace but no prefix.
 *
 * <p>A plain .xsl/.xml/.out test cannot see this: the result would have to be
 * compared by expanded name (the prefixes differ legitimately between
 * processors), which passes whichever prefixes are used. This testlet
 * checks the serialized result directly, without insisting on any
 * particular prefix:</p>
 * <ul>
 * <li>each element is in the expected namespace;</li>
 * <li>each namespace URI is declared at most once per output document;</li>
 * <li>repeating the transformation (the original report ran it in a loop)
 * does not make the processor use new prefixes: the number of distinct
 * prefixes seen over all runs stays bounded by the number of
 * namespaces.</li>
 * </ul>
 * Passes on the interpretive processor (default namespace) and on a fixed
 * xsltc (one prefix per namespace, e.g. ns0/ns1).
 */
public class Jira_xalanj_2785 extends TestletImpl
{
  static { thisClassName = "Jira_xalanj_2785"; }

  static final String ORDER_NS = "http://www.example.com/schema/order/1";
  static final String AUDIT_NS = "http://www.example.com/schema/audit/1";

  /** Number of times to repeat the transformation, as the report did. */
  static final int RUNS = 5;

  public String getDescription()
  {
    return "Jira issue XALANJ-2785 (xsltc invents a new namespace prefix for every generated element).";
  }

  public void execute(Datalet d)
  {
    logger.logMsg(Logger.STATUSMSG, "Testing " + getDescription());

    String stylesheet =
        "<?xml version='1.0' encoding='UTF-8'?>\n"
      + "<xsl:stylesheet version='1.0' xmlns:xsl='http://www.w3.org/1999/XSL/Transform'>\n"
      + "  <xsl:output omit-xml-declaration='yes'/>\n"
      + "  <xsl:template match='node() | @*'>\n"
      + "    <xsl:copy><xsl:apply-templates select='node() | @*'/></xsl:copy>\n"
      + "  </xsl:template>\n"
      + "  <xsl:template match='*[ancestor-or-self::order]'>\n"
      + "    <xsl:element name='{name()}' namespace='" + ORDER_NS + "'>\n"
      + "      <xsl:apply-templates select='node() | @*'/>\n"
      + "    </xsl:element>\n"
      + "  </xsl:template>\n"
      + "  <xsl:template match='*[ancestor-or-self::audit]'>\n"
      + "    <xsl:element name='{name()}' namespace='" + AUDIT_NS + "'>\n"
      + "      <xsl:apply-templates select='node() | @*'/>\n"
      + "    </xsl:element>\n"
      + "  </xsl:template>\n"
      + "</xsl:stylesheet>\n";

    // Wide and deep: 4 + 3 siblings, 5 levels, in two namespaces
    String document =
        "<root>"
      + "<order>"
      + "<header><id/><date/><customer><name/><address><street/><city/><zip/></address></customer></header>"
      + "<items>"
      + "<item><sku/><qty/><price/></item><item><sku/><qty/><price/></item>"
      + "<item><sku/><qty/><price/></item><item><sku/><qty/><price/></item>"
      + "</items>"
      + "</order>"
      + "<audit>"
      + "<entry><who/><what/><when/></entry><entry><who/><what/><when/></entry>"
      + "<entry><who/><what/><when/></entry>"
      + "</audit>"
      + "</root>";

    try
    {
      // Several Transformers from one Templates object: the prefix counter
      // is shared between them in xsltc.
      Templates templates = TransformerFactory.newInstance()
          .newTemplates(new StreamSource(new StringReader(stylesheet)));

      Set allPrefixes = new HashSet();
      for (int run = 0; run < RUNS; run++)
      {
        String result = transform(templates, document);
        logger.logMsg(Logger.TRACEMSG, "run " + run + " output: " + result);
        checkRun(run, result, allPrefixes);
      }

      // Namespaces in the result: order and audit
      int maxPrefixes = 2;
      if (allPrefixes.size() <= maxPrefixes)
        logger.checkPass("Prefixes used over " + RUNS + " runs stayed bounded: " + allPrefixes);
      else
        logger.checkFail("Prefixes used over " + RUNS + " runs grew to "
            + allPrefixes.size() + " (expected at most " + maxPrefixes + "): " + allPrefixes);
    }
    catch (Exception e)
    {
      logger.logThrowable(Logger.ERRORMSG, e, "Transform threw non-expected");
      logger.checkErr("Transform threw non-expected: " + e.toString());
    }
  }

  private String transform(Templates templates, String document) throws Exception
  {
    StringWriter writer = new StringWriter();
    templates.newTransformer().transform(
        new StreamSource(new StringReader(document)), new StreamResult(writer));
    return writer.toString();
  }

  /** Check one output document, and collect the prefixes it used. */
  private void checkRun(int run, String result, Set allPrefixes) throws Exception
  {
    DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
    dbf.setNamespaceAware(true);
    Document doc = dbf.newDocumentBuilder().parse(new InputSource(new StringReader(result)));

    // namespace URI -> number of xmlns declarations of that URI
    Map declarations = new HashMap();
    int[] wrongNamespace = new int[1];
    walk(doc.getDocumentElement(), declarations, allPrefixes, wrongNamespace);

    if (wrongNamespace[0] == 0)
      logger.checkPass("Run " + run + ": every element is in its expected namespace");
    else
      logger.checkFail("Run " + run + ": " + wrongNamespace[0]
          + " element(s) are in the wrong namespace");

    checkDeclared(run, declarations, ORDER_NS);
    checkDeclared(run, declarations, AUDIT_NS);
  }

  private void checkDeclared(int run, Map declarations, String uri)
  {
    Integer count = (Integer) declarations.get(uri);
    int n = (count == null) ? 0 : count.intValue();
    // 0 is acceptable too: a processor that kept the prefix off the wire
    // is not our concern, the elements' namespaces are checked separately.
    if (n <= 1)
      logger.checkPass("Run " + run + ": " + uri + " declared " + n + " time(s)");
    else
      logger.checkFail("Run " + run + ": " + uri + " declared " + n
          + " times, expected at most once");
  }

  /**
   * Recursively check an element: its namespace, its prefix, and any
   * namespace declarations it carries.
   */
  private void walk(Element element, Map declarations, Set allPrefixes,
                    int[] wrongNamespace)
  {
    String expected = null;
    for (Node p = element; p != null && p.getNodeType() == Node.ELEMENT_NODE; p = p.getParentNode())
    {
      String local = p.getLocalName();
      if ("order".equals(local)) { expected = ORDER_NS; break; }
      if ("audit".equals(local)) { expected = AUDIT_NS; break; }
    }
    String actual = element.getNamespaceURI();
    if (expected == null ? actual != null : !expected.equals(actual))
      wrongNamespace[0]++;

    if (element.getPrefix() != null)
      allPrefixes.add(element.getPrefix());

    NamedNodeMap attrs = element.getAttributes();
    for (int i = 0; i < attrs.getLength(); i++)
    {
      Node a = attrs.item(i);
      if (XMLConstants.XMLNS_ATTRIBUTE_NS_URI.equals(a.getNamespaceURI()))
      {
        Integer c = (Integer) declarations.get(a.getNodeValue());
        declarations.put(a.getNodeValue(), Integer.valueOf(c == null ? 1 : c.intValue() + 1));
      }
    }

    for (Node child = element.getFirstChild(); child != null; child = child.getNextSibling())
    {
      if (child.getNodeType() == Node.ELEMENT_NODE)
        walk((Element) child, declarations, allPrefixes, wrongNamespace);
    }
  }

}  // end of class
