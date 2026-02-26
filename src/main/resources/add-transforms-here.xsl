<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
	xmlns:xs="http://www.w3.org/2001/XMLSchema"
	xmlns:xlink="http://www.w3.org/1999/xlink"
	exclude-result-prefixes="#all"
	version="2.0">

	<!-- 
        Parameter passed from Java (XsltTestRunner).
        Used to dynamically determine the output directory for all generated result
	documents.
    -->
	<xsl:param name="output-dir" />

	<!-- 
        Main template that matches the root <book> element.
    -->
	<xsl:template match="/book">
		<!-- Same-named elements for attributes -->
		<xsl:variable name="bookId" select="@id" />
		<xsl:variable name="bookXd" select="@xd" />
		<!-- Copy book-meta -->
		<xsl:variable name="bookTitle" select="book-meta/title" />
		<xsl:variable name="bookAuthors" select="book-meta/author" />

		<!-- Book Summary -->
		<!--   Create book-summary document using xsl:result-document.-->

		<xsl:result-document href="{$output-dir}/book-summary-{$bookId}.xml"
			indent="yes">
			<book-summary id="{$bookId}">
				<id>
					<xsl:value-of select="$bookId" />
				</id>
				<xd>
					<xsl:value-of select="$bookXd" />
				</xd>
				<!-- Copy entire book-meta-->
				<xsl:copy-of select="book-meta" />
				<!-- Count all book-part -->
				<book-part-count>
					<xsl:value-of select="count(book-part)" />
				</book-part-count>
				<!-- Count only chapter-type book parts -->
				<chapter-count>
					<xsl:value-of select="count(book-part[@type='chapter'])" />
				</chapter-count>
				<first-chapter-title>
					<xsl:value-of select="(book-part[@type='chapter']/title)[1]" />
				</first-chapter-title>
			</book-summary>
		</xsl:result-document>

		<!-- Book Part Summaries -->
		<!-- 
            Iterate over each book-part -->
		<xsl:for-each select="book-part">
			<xsl:variable name="partAuthors" select="author" />

			<xsl:result-document href="{$output-dir}/book-part-{@id}.xml"
				indent="yes">
				<book-part-summary id="{@id}">

					<!-- Book-level information -->
					<book-info>
						<title>
							<xsl:value-of select="$bookTitle" />
						</title>
						<id>
							<xsl:value-of select="$bookId" />
						</id>
						<xd>
							<xsl:value-of select="$bookXd" />
						</xd>
					</book-info>
					<!-- Chapter content section (title + body) -->
					<chapter-content>
						<title>
							<xsl:value-of select="title" />
						</title>
						<body>
							<xsl:copy-of select="body/*" />
						</body>
					</chapter-content>
					<!-- 
                        Contributors section - Merge book-level and part-level authors
                        using XPath union operator (|).
                    -->
					<contributors>
						<xsl:for-each select="$bookAuthors | $partAuthors">
							<xsl:copy-of select="." />
						</xsl:for-each>
					</contributors>
				</book-part-summary>
			</xsl:result-document>

		</xsl:for-each>

	</xsl:template>

</xsl:stylesheet>
