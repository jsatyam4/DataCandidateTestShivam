package pubfactory.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.HashMap;

import javax.xml.transform.stream.StreamSource;

import org.apache.commons.lang3.StringUtils;
import org.junit.BeforeClass;
import org.junit.Test;

import net.sf.saxon.s9api.DocumentBuilder;
import net.sf.saxon.s9api.Processor;
import net.sf.saxon.s9api.SaxonApiException;
import net.sf.saxon.s9api.XPathCompiler;
import net.sf.saxon.s9api.XPathSelector;
import net.sf.saxon.s9api.XdmItem;
import net.sf.saxon.s9api.XdmNode;

/**
 * This is a very basic test class that does not test all of the criteria. 
 * Feel free to add new tests and add assertions to the existing test.
 * You may also add additional sample XML files and write tests or test classes for those.
 * Please submit any additions as a part of your PR.
 *
 */
public class XsltTestEvaluator {

    private static Processor xmlProcessor = new Processor(false);

    private static XPathCompiler xpathCompiler;
    private static DocumentBuilder xmlDocumentBuilder;
    private static XPathSelector idAttributeSelector;
    private static XPathSelector authorCountSelector;
    private static HashMap<String, XdmNode> idNodeMap;

    @BeforeClass
    public static void setUp() throws Exception {
        // Perform transform on sample 1
        XsltTestRunner.runTransformOnSample1();

        // Determine whether there is adequate output to evaluate
        File outputDir = new File(XsltTestRunner.OUTPUT_DIR_NAME);
        assertTrue("output directory " + outputDir + " was either null or otherwise not a directory.  Cannot continue with tests",
                outputDir != null && outputDir.isDirectory());
        assertTrue("ouput directory should have at least 5 (ideally, exactly 5) files.  Cannot continue with tests.", outputDir.listFiles().length >= 5);

        // Prepare xpath processor, id selector, and sample XML node
        xmlDocumentBuilder = xmlProcessor.newDocumentBuilder();
        xmlDocumentBuilder.setDTDValidation(false);

        xpathCompiler = xmlProcessor.newXPathCompiler();
        idAttributeSelector = xpathCompiler.compile("/*/@id").load();
        authorCountSelector = xpathCompiler.compile("count(//author)").load();

        // Check and create map of each output file
        idNodeMap = new HashMap<String, XdmNode>();
        for (File outputFile : outputDir.listFiles()) {
            assertTrue("unreadable file found in outputfiles: " + outputFile.getName(), outputFile.canRead());
            try {
                StreamSource outputSource = new StreamSource(outputFile);
                XdmNode outputNode = xmlDocumentBuilder.build(outputSource);
                idAttributeSelector.setContextItem(outputNode);
                XdmItem idXdmItem = idAttributeSelector.evaluateSingle();
                assertNotNull("No top-level id attribute found in " + outputFile.getName(), idXdmItem);
                String id = idXdmItem.getStringValue();
                assertTrue("Id of " + outputFile.getName() + " was blank", StringUtils.isNotBlank(id));
                idNodeMap.put(id, outputNode);
            } catch (SaxonApiException e) {
                assertTrue("SaxonApiException while evaluating " + outputFile.getName() + ". Cannot continue with tests", false);
            }
        }
    }

    @Test
    public void testBookOutput() throws Exception {
        XdmNode bookNode = idNodeMap.get("1234");
        assertNotNull("Book output file could not be found by ID", bookNode);
        authorCountSelector.setContextItem(bookNode);
        assertEquals("Unexpected number of authors in book output file", "1", authorCountSelector.evaluateSingle().getStringValue());
    }

    @Test
    public void testFrontMatterOutput() throws Exception {
        XdmNode chapterNode = idNodeMap.get("1");
        assertNotNull("Front matter output file could not be found by ID", chapterNode);
        authorCountSelector.setContextItem(chapterNode);
        assertEquals("Unexpected number of authors in front matter output file", "1", authorCountSelector.evaluateSingle().getStringValue());
    }

    @Test
    public void testChapter1Output() throws Exception {
        XdmNode chapterNode = idNodeMap.get("2");
        assertNotNull("Chapter 1 output file could not be found by ID", chapterNode);
        authorCountSelector.setContextItem(chapterNode);
        assertEquals("Unexpected number of authors in chapter 1 output file", "2", authorCountSelector.evaluateSingle().getStringValue());
    }

    @Test
    public void testChapter2Output() throws Exception {
        XdmNode chapterNode = idNodeMap.get("3");
        assertNotNull("Chapter 2 output file could not be found by ID", chapterNode);
        authorCountSelector.setContextItem(chapterNode);
        assertEquals("Unexpected number of authors in chapter 2 output file", "1", authorCountSelector.evaluateSingle().getStringValue());
    }

    @Test
    public void testBackMatterOutput() throws Exception {
        XdmNode chapterNode = idNodeMap.get("4");
        assertNotNull("Back Matter output file could not be found by ID", chapterNode);
        authorCountSelector.setContextItem(chapterNode);
        assertEquals("Unexpected number of authors in back matter output file", "1", authorCountSelector.evaluateSingle().getStringValue());
    }

}
