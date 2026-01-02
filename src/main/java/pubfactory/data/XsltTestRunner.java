package pubfactory.data;

import java.io.File;

import javax.xml.transform.Result;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

/**
 * This is a very basic main class that will execute the transform against the example XML.
 * Run this as a Java Application to see the current state of your output. 
 * You may add additional sample XML files or XSLT transforms and add to the tested method and/or new methods.
 * Please submit any additions as a part of your PR.
 *
 */
public class XsltTestRunner {

    /* Update this transform */
    public static final String TRANSFORM_LOCATION = "src/main/resources/add-transforms-here.xsl";

    /* Sample XML.  
     * Other samples may be used to evaluate provided answer.  
     * You may add any samples you'd like to test against yourself. */
    public static final String SAMPLE_1_LOCATION = "src/main/resources/fake_book_sample_1.xml";

    /* output directory expected to be used by the XSLT, and tested against in tests. */
    public static final String OUTPUT_DIR_NAME = "resultDocs";

    public static void main(String[] args) {
        runTransformOnSample1();
    }

    public static void runTransformOnSample1() {
        try {
            TransformerFactory factory = TransformerFactory.newInstance(
                    "net.sf.saxon.TransformerFactoryImpl", null);
            Source xslt = new StreamSource(new File(TRANSFORM_LOCATION));

            Transformer transformer = factory.newTransformer(xslt);
            transformer.setParameter("output-dir", OUTPUT_DIR_NAME);

            Source xmlSource = new StreamSource(new File(SAMPLE_1_LOCATION));
            /** We are not expecting anything in this output file.  
             * We expect separate files to be created for each requirement */
            Result noopOutputTarget = new StreamResult(new File("noopOutput.xml"));

            transformer.transform(xmlSource, noopOutputTarget);
            System.out.println("Transformation completed without errors!");
        } catch (TransformerException e) {
            e.printStackTrace();
        }
    }

}
