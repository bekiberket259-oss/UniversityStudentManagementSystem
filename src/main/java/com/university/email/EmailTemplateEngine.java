package com.university.email;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class EmailTemplateEngine {

    private static final Logger logger = LoggerFactory.getLogger(EmailTemplateEngine.class);
    private final TemplateEngine templateEngine;

    public EmailTemplateEngine(String templatesPath) {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix(templatesPath);          // e.g., "/templates/email/"
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");
        resolver.setCacheable(true);

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);
    }

    /**
     * Processes the given template with the provided variables.
     *
     * @param templateName the template file name without ".html" (e.g., "welcome")
     * @param variables    a map of variables accessible in the template
     * @return the processed HTML string, or a fallback error message
     */
    public String process(String templateName, Map<String, Object> variables) {
        try {
            Context ctx = new Context();
            ctx.setVariables(variables);
            return templateEngine.process(templateName, ctx);
        } catch (Exception e) {
            logger.error("Failed to process template '{}'", templateName, e);
            return "<html><body><p>Error loading email template. Please contact support.</p></body></html>";
        }
    }
}