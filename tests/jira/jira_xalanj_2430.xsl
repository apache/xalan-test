<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" 
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:ns1="http://foo/ns1" 
                xmlns:ns2="http://bar/ns2"
                exclude-result-prefixes="ns1 ns2">
  
  <xsl:output method="xml"/>
  
  <xsl:variable name="var1">
    <xsl:variable name="var2">
      <xsl:value-of select="/ns1:outer/ns2:inner"/>
    </xsl:variable>
    <xsl:value-of select="concat('Name:', $var2)"/>
  </xsl:variable>
  
  <xsl:template match="/">
    <Output xmlns="http://baz/ns3">
      <xsl:apply-templates/>
    </Output>
  </xsl:template>
  
  <xsl:template match="ns2:inner">
    <Ns1In>
      <xsl:value-of select="."></xsl:value-of>
    </Ns1In>
    <Ns1Out>
      <xsl:value-of select="$var1"/>
    </Ns1Out>
  </xsl:template>
</xsl:stylesheet>
