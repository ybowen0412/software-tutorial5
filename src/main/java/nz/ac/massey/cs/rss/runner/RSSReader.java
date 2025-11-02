package nz.ac.massey.cs.rss.runner;

import nz.ac.massey.cs.sdc.parsers.*;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.Unmarshaller;
import java.io.File;
import java.util.List;

public class RSSReader {

    public static void main(String[] args) {
        try {

            //JAXB initialization
            JAXBContext jaxbContext = JAXBContext.newInstance(ObjectFactory.class);
            Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();

            File xmlFile = new File("media-technology.xml");
            System.out.println( xmlFile.getName() + "\n");

            Rss rss = (Rss) unmarshaller.unmarshal(xmlFile);
            RssChannel channel = rss.getChannel();

            if (channel == null) {
                return;
            }

            try {
                List<RssItem> directItems = channel.getItem();
                if (directItems != null && !directItems.isEmpty()) {
                    processItems(directItems);
                    return;
                } else {
                    System.out.println("getItem()返回空列表或null");
                }
            } catch (Exception e) {
                System.out.println( e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("发生错误：" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 处理items列表
     */
    private static void processItems(List<RssItem> items) {
        for (int i = 0; i < items.size(); i++) {
            processItem(items.get(i));
        }

    }

    /**
     * 处理单个RssItem
     */
    private static void processItem(RssItem item) {
        String title = "Title not found";
        String description = "Description not found";
        String link = "Link not found";

        try {
            // Process using JAXBElement approach
            List<Object> itemElements = item.getTitleOrDescriptionOrLink();

            if (itemElements != null) {
                for (Object element : itemElements) {
                    if (element instanceof JAXBElement) {
                        JAXBElement<?> jaxbElement = (JAXBElement<?>) element;
                        String elementName = jaxbElement.getName().getLocalPart();
                        Object value = jaxbElement.getValue();

                        if (value != null) {
                            switch (elementName) {
                                case "title":
                                    title = value.toString().trim();
                                    break;
                                case "description":
                                    description = value.toString().trim();
                                    break;
                                case "link":
                                    link = value.toString().trim();
                                    break;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error processing item: " + e.getMessage());
        }

        // Output results
        System.out.println("title: " + title);
        System.out.println("description:");
        if (description.isEmpty() || "Description not found".equals(description)) {
            System.out.println(" (No description content)");
        } else {
            String formattedDesc = description.replaceAll("\n", "\n ");
            System.out.println(" " + formattedDesc);
        }
        System.out.println("link: " + link);
    }
}