---
marp: true
theme: catppuccin
paginate: true
footer: 'Flights, Failures and Forks · JUG Milano · 19 November 2026'
---

<!-- _class: title -->
<!-- _paginate: false -->
<!-- _footer: '' -->

# Flights, Failures and Forks

## Structured Concurrency and Algebraic Data Types in Java

Riccardo Cardin · JUG Milano · 19 November 2026

---

<!-- _class: agenda -->

# Agenda

1. Who I am
2. Setup
3. Algebraic Data Types
4. Structured Concurrency
5. Conclusions
6. Other projects
7. Q&A?

---

# Who I am

<div class="who">
<img src="img/riccardo.png" alt="Riccardo Cardin">
<div>

## Riccardo Cardin

- Senior Software Engineer @ **Lastminute.com**
- Main lecturer at the **University of Padua** (Software Engineering)
- Passionate blogger at **Rock The JVM**
- Maintainer of many OS projects both in **Scala** and **Kotlin**

</div>
</div>

---

# Who I am: links

<div class="qr-grid four">
<div><img src="img/qr/blog.png" alt="QR code of the blog"><h3>Blog</h3><p>blog.rcard.in</p></div>
<div><img src="img/qr/linkedin.png" alt="QR code of the LinkedIn profile"><h3>LinkedIn</h3><p>linkedin.com/in/riccardocardin</p></div>
<div><img src="img/qr/github.png" alt="QR code of the GitHub profile"><h3>GitHub</h3><p>github.com/rcardin</p></div>
<div><img src="img/qr/x.png" alt="QR code of the X account"><h3>X</h3><p>x.com/riccardo_cardin</p></div>
</div>

---

# Setup

- **JDK 27**
- The `--enable-preview` flag
- ...an open mind 🤪

---

# Algebraic Data Types

> Types make illegal states unrepresentable.

Based on the article:

- [ADTs (Algebraic Data Types) in Java](https://rockthejvm.com/articles/algebraic-data-types-in-java) (**Rock The JVM**)

## Let's code!

---

# Structured Concurrency

> Scope makes leaked threads impossible.

Based on the articles:

- [Project Loom: Structured Concurrency in Java](https://rockthejvm.com/articles/structured-concurrency-in-java#cancelling-a-task) (**Rock The JVM**)
- [Project Loom: Structured Concurrency in JDK 25 - What's New](https://rockthejvm.com/articles/structured-concurrency-jdk-25) (**Rock The JVM**)


## Let's code!

---

# Conclusions

- **Model what can happen.** Records are AND, sealed interfaces are OR.
  The compiler finds the case that you forgot.
- **Let a block of code own its threads.** When the scope closes, nothing is left running.
- **Cancellation is interruption.** Never swallow an `InterruptedException`.
- **The Joiner is the policy.** It is the place where a failure can become a value.
- The API is a preview in JDK 27. It is proposed as final in **JDK 28**.


---

# Other projects

<div class="qr-grid two">
<div><img src="img/qr/eezo.png" alt="QR code of Eezo"><h3>Eezo</h3><p>A Scala 3 web framework: your data model is the source of truth for tables, forms, routes and the JSON API.<br>eezo.io</p></div>
<div><img src="img/qr/yaes.png" alt="QR code of YAES"><h3>λÆS (YAES)</h3><p>Algebraic effects for Scala 3: modular, composable, and built on virtual threads.<br>yaes.io</p></div>
</div>

---

<!-- _class: questions -->

# Questions?

Thank you!
