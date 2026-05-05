package xyz.ryansbeanfactory.writer;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import xyz.ryansbeanfactory.entity.BlogPost;
import xyz.ryansbeanfactory.entity.BlogType;

import java.util.Scanner;

public class BlogWriter {

    static void main(String[] args) {

        String dbPath = System.getProperty("user.dir") + "/../shared/src/main/resources/databases/blog.db";

        SessionFactory sessionFactory = new Configuration()
                .configure("hibernate.cfg.xml")
                .setProperty("hibernate.connection.driver_class", "org.sqlite.JDBC")
                .setProperty("hibernate.connection.url", "jdbc:sqlite:" + dbPath)
                .addAnnotatedClass(BlogPost.class)
                .buildSessionFactory();

        Scanner scanner = new Scanner(System.in);

        System.out.print("Blog type (TECH / LITERATURE / MISC): ");
        BlogType type = BlogType.valueOf(scanner.nextLine().trim().toUpperCase());

        System.out.print("Title: ");
        String title = scanner.nextLine().trim();

        System.out.print("Slug (e.g. connected-africa-summit-2026): ");
        String slug = scanner.nextLine().trim();

        System.out.print("Summary (one or two sentences): ");
        String summary = scanner.nextLine().trim();

        System.out.println("Content (paste, then type END on a new line):");
        StringBuilder content = new StringBuilder();
        String line;
        while (!(line = scanner.nextLine()).equals("END")) {
            content.append(line).append("\n");
        }

        System.out.print("Publish now? (y/n): ");
        boolean publish = scanner.nextLine().trim().equalsIgnoreCase("y");

        BlogPost post = new BlogPost();
        post.setBlogType(type);
        post.setBlogTitle(title);
        post.setBlogSlug(slug);
        post.setBlogSummary(summary);
        post.setBlogContent(content.toString().trim());
        post.setPublished(publish);

        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            session.persist(post);
            session.getTransaction().commit();
            System.out.println("Saved: \"" + title + "\"");
        }

        sessionFactory.close();
    }
}