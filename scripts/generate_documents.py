#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Génère le rapport Word et la présentation PowerPoint du projet Duskwood.

Installation:
    python -m pip install python-docx python-pptx

Exécution:
    python scripts/generate_documents.py

Sorties:
    livrables/Duskwood_Rapport.docx
    livrables/Duskwood_Presentation.pptx
"""

from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.shared import Cm, Inches, Pt, RGBColor

from pptx import Presentation
from pptx.dml.color import RGBColor as PptRgbColor
from pptx.enum.shapes import MSO_SHAPE
from pptx.enum.text import PP_ALIGN
from pptx.util import Inches as PptInches, Pt as PptPt


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "livrables"
OUT.mkdir(parents=True, exist_ok=True)

FOREST = "173F32"
FOREST_DARK = "102F26"
GREEN = "2F7655"
GOLD = "C99A3B"
CREAM = "F6F7F2"
INK = "25352D"


def set_cell_shading(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = tc_pr.find("{http://schemas.openxmlformats.org/wordprocessingml/2006/main}shd")
    if shd is None:
        from docx.oxml import OxmlElement
        shd = OxmlElement("w:shd")
        tc_pr.append(shd)
    shd.set("{http://schemas.openxmlformats.org/wordprocessingml/2006/main}fill", fill)


def set_repeat_table_header(row):
    tr_pr = row._tr.get_or_add_trPr()
    from docx.oxml import OxmlElement
    tbl_header = OxmlElement("w:tblHeader")
    tbl_header.set("{http://schemas.openxmlformats.org/wordprocessingml/2006/main}val", "true")
    tr_pr.append(tbl_header)


def add_word_heading(document, text, level=1):
    paragraph = document.add_heading(text, level=level)
    return paragraph


def add_word_table(document, headers, rows, widths=None):
    table = document.add_table(rows=1, cols=len(headers))
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.style = "Table Grid"

    header = table.rows[0]
    set_repeat_table_header(header)
    for i, value in enumerate(headers):
        cell = header.cells[i]
        set_cell_shading(cell, FOREST)
        cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
        paragraph = cell.paragraphs[0]
        paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
        run = paragraph.add_run(str(value))
        run.bold = True
        run.font.color.rgb = RGBColor(255, 255, 255)

    for ridx, row_values in enumerate(rows):
        row = table.add_row()
        if ridx % 2:
            for cell in row.cells:
                set_cell_shading(cell, CREAM)
        for i, value in enumerate(row_values):
            cell = row.cells[i]
            cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
            paragraph = cell.paragraphs[0]
            paragraph.add_run(str(value))

    if widths:
        for row in table.rows:
            for i, width in enumerate(widths):
                row.cells[i].width = Cm(width)
    document.add_paragraph()
    return table


def generate_word():
    doc = Document()
    section = doc.sections[0]
    section.top_margin = Cm(2)
    section.bottom_margin = Cm(2)
    section.left_margin = Cm(2)
    section.right_margin = Cm(2)

    styles = doc.styles
    styles["Normal"].font.name = "Aptos"
    styles["Normal"].font.size = Pt(10.5)
    styles["Normal"].font.color.rgb = RGBColor.from_string(INK)
    for name, size, color in [("Title", 32, FOREST), ("Heading 1", 20, FOREST), ("Heading 2", 14, GREEN)]:
        style = styles[name]
        style.font.name = "Aptos Display"
        style.font.size = Pt(size)
        style.font.color.rgb = RGBColor.from_string(color)

    title = doc.add_paragraph()
    title.alignment = WD_ALIGN_PARAGRAPH.CENTER
    title.add_run("DUSKWOOD").bold = True
    title.runs[0].font.size = Pt(36)
    title.runs[0].font.color.rgb = RGBColor.from_string(FOREST)

    subtitle = doc.add_paragraph()
    subtitle.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = subtitle.add_run("Gestion d'une coopérative agricole")
    run.bold = True
    run.font.size = Pt(18)
    run.font.color.rgb = RGBColor.from_string(GREEN)

    doc.add_paragraph("Projet Spring Boot — Thème 17", style="Subtitle").alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph("INPTIC — Licence 2 Génie Informatique — 2025-2026").alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_paragraph("Réalisé en travail individuel", style="Subtitle").alignment = WD_ALIGN_PARAGRAPH.CENTER
    doc.add_page_break()

    add_word_heading(doc, "Sommaire", 1)
    sommaire = [
        "1. Introduction",
        "2. Analyse des besoins",
        "3. Conception",
        "4. Réalisation",
        "5. Tests",
        "6. Difficultés rencontrées et solutions",
        "7. Conclusion",
        "Annexe A — Script SQL",
        "Annexe B — Plan du rapport",
    ]
    for item in sommaire:
        doc.add_paragraph(item)
    doc.add_page_break()

    add_word_heading(doc, "1. Introduction", 1)
    doc.add_paragraph(
        "Une coopérative agricole regroupe plusieurs agriculteurs qui vendent leurs productions collectivement. "
        "Dans le contexte étudié, le calcul des parts de revenus et la gestion des avances d'intrants étaient effectués "
        "manuellement, ce qui exposait le processus à des erreurs et à des contestations."
    )
    add_word_heading(doc, "1.1 Problématique", 2)
    doc.add_paragraph(
        "Comment développer une application centralisée permettant de suivre les adhérents, les parcelles, les cultures, "
        "les récoltes, les stocks, les intrants à crédit, les ventes collectives et de répartir équitablement les revenus ?"
    )
    add_word_heading(doc, "1.2 Objectifs", 2)
    for text in [
        "Fournir une gestion centralisée des informations agricoles.",
        "Sécuriser les opérations selon les rôles des utilisateurs.",
        "Automatiser le calcul au prorata des revenus.",
        "Déduire automatiquement les crédits d'intrants.",
        "Présenter les indicateurs saisonniers dans un tableau de bord.",
        "Proposer le bilan d'une campagne avant ou après sa clôture.",
    ]:
        doc.add_paragraph(text, style="List Bullet")

    add_word_heading(doc, "2. Analyse des besoins", 1)
    add_word_heading(doc, "2.1 Acteurs", 2)
    add_word_table(doc, ["Acteur", "Responsabilités principales"], [
        ["Gestionnaire", "Gère les adhérents, parcelles, cultures, campagnes, ventes, récoltes, intrants et rapports."],
        ["Magasinier", "Gère les récoltes, le stock, les intrants et les distributions."],
        ["Adhérent", "Consulte ses livraisons, ses crédits et ses revenus."],
    ], [3.5, 12.5])

    add_word_heading(doc, "2.2 Fonctionnalités", 2)
    add_word_table(doc, ["Code", "Fonctionnalité", "Implémentation"], [
        ["F1", "Adhérents, parcelles et cultures", "CRUD complet avec formulaires validés."],
        ["F2", "Récoltes livrées", "Enregistrement lié à l'adhérent, la culture et la campagne."],
        ["F3", "Stock en entrepôt", "Consultation du stock des produits agricoles et intrants."],
        ["F4", "Distribution d'intrants à crédit", "Contrôle du stock, calcul du montant et historique."],
        ["F5", "Ventes collectives", "Saisie de l'acheteur, quantité, prix et campagne."],
        ["F6", "Répartition des revenus", "Calcul au prorata puis déduction des crédits."],
        ["F7", "Bilan de campagne", "Totaux, ventes, crédits, répartitions et quantités par culture."],
    ], [1.5, 6, 8.5])

    add_word_heading(doc, "2.3 Règles de gestion", 2)
    add_word_table(doc, ["Règle", "Description", "Application"], [
        ["R1", "Revenu réparti au prorata", "Revenu culturel × quantité livrée / quantité totale livrée."],
        ["R2", "Crédit d'intrants déduit", "Revenu net = revenu brut − crédits d'intrants."],
        ["R3", "Campagne clôturée verrouillée", "Toute saisie liée à la campagne est refusée."],
    ], [2, 6, 8])

    add_word_heading(doc, "3. Conception", 1)
    add_word_heading(doc, "3.1 Architecture générale", 2)
    doc.add_paragraph(
        "Duskwood suit une architecture en couches Spring MVC : contrôleurs, services métier, repositories Spring Data JPA, "
        "entités JPA, vues Thymeleaf et configuration de sécurité."
    )
    add_word_heading(doc, "3.2 Modèle conceptuel", 2)
    add_word_table(doc, ["Entité", "Informations principales", "Relations"], [
        ["Adherent", "Matricule, nom, prénom, téléphone, village", "Possède des parcelles et effectue des livraisons."],
        ["Parcelle", "Référence, superficie, localisation", "Appartient à un adhérent et une culture."],
        ["Culture", "Nom", "Associée aux parcelles, récoltes et ventes."],
        ["Campagne", "Libellé, dates, état de clôture", "Relie récoltes, ventes et distributions."],
        ["Recolte", "Quantité livrée, date", "Adhérent, culture, campagne."],
        ["StockProduit", "Produit, quantité", "Utilisé pour le suivi de l'entrepôt."],
        ["Intrant", "Type, prix, stock", "Distribué à crédit aux adhérents."],
        ["Vente", "Acheteur, quantité, prix", "Associe campagne et culture."],
        ["RepartitionRevenu", "Brut, crédit, net", "Résultat figé pour chaque adhérent."],
    ], [3.2, 6.2, 6.6])

    add_word_heading(doc, "3.3 Sécurité", 2)
    doc.add_paragraph(
        "Spring Security protège les URLs selon les rôles. Les mots de passe sont encodés avec BCrypt. "
        "L'espace adhérent est isolé des écrans administratifs, tandis que le gestionnaire dispose de tous les droits."
    )

    add_word_heading(doc, "4. Réalisation", 1)
    add_word_heading(doc, "4.1 Stack technique", 2)
    add_word_table(doc, ["Composant", "Technologie"], [
        ["Langage", "Java 17"],
        ["Framework", "Spring Boot 3.5.6"],
        ["Persistance", "Spring Data JPA / Hibernate"],
        ["Base de données", "MySQL 8"],
        ["Sécurité", "Spring Security 6"],
        ["Vues", "Thymeleaf + Bootstrap 5.3.3"],
        ["Graphique", "Chart.js 4.4.1"],
        ["Tests", "JUnit 5 + Mockito"],
    ], [5, 11])

    add_word_heading(doc, "4.2 Structure des packages", 2)
    doc.add_paragraph(
        "config contient la sécurité et les données de démonstration ; entity contient les entités JPA ; repository contient "
        "les accès aux données ; service contient les règles métier ; controller traite les requêtes HTTP ; dto contient "
        "les formulaires ; exception centralise les erreurs métier ; templates contient les vues Thymeleaf."
    )

    add_word_heading(doc, "4.3 Répartition des revenus", 2)
    doc.add_paragraph(
        "Lors de la clôture, le service accumule les récoltes par culture, calcule les revenus par culture à partir des ventes, "
        "puis détermine la part de chaque adhérent au prorata des quantités livrées. Les crédits d'intrants sont ensuite soustraits."
    )

    add_word_heading(doc, "5. Tests", 1)
    doc.add_paragraph("Les tests unitaires utilisent JUnit 5 et Mockito afin d'isoler les services des repositories.")
    add_word_table(doc, ["Classe testée", "Scénarios principaux"], [
        ["CampagneServiceTest", "Calcul de répartition, clôture, revenus brut/net."],
        ["IntrantServiceTest", "Stock insuffisant, distribution, annulation."],
        ["RecolteServiceTest", "Campagne ouverte, saisie valide, erreurs métier."],
        ["StockServiceTest", "Calcul du stock total disponible."],
        ["VenteServiceTest", "Montant de vente, mise à jour du stock."],
    ], [5.5, 10.5])
    doc.add_paragraph("Commande d'exécution : mvn test")

    add_word_heading(doc, "6. Difficultés rencontrées et solutions", 1)
    add_word_table(doc, ["Difficulté", "Solution apportée"], [
        ["Calcul de répartition complexe", "Agrégation par culture puis division avec deux décimales."],
        ["Clôture permettant encore des saisies", "Vérification systématique de l'état ouvert dans les services."],
        ["Contrôle des stocks", "Vérification avant chaque distribution et restitution lors d'une annulation."],
        ["Sécurité par rôle", "Règles Spring Security et vérification côté contrôleurs."],
        ["Interface uniforme", "Fragment Thymeleaf commun avec Bootstrap et thème agricole."],
    ], [6, 10])

    add_word_heading(doc, "7. Conclusion", 1)
    doc.add_paragraph(
        "Duskwood répond aux fonctionnalités obligatoires du thème 17 : gestion des adhérents, récoltes, stocks, intrants, "
        "ventes, campagnes et répartition des revenus. Le projet démontre l'utilisation cohérente de Spring Boot, JPA, "
        "Spring Security, Thymeleaf et Bootstrap."
    )
    doc.add_paragraph(
        "Des extensions possibles sont le relevé individuel en PDF, des graphiques davantage personnalisés, "
        "les migrations automatisées de base de données, les tests d'intégration et le déploiement en environnement cloud."
    )

    doc.add_page_break()
    add_word_heading(doc, "Annexe A — Script SQL", 1)
    code = doc.add_paragraph()
    code.style = doc.styles["No Spacing"]
    code.add_run(
        "CREATE DATABASE IF NOT EXISTS cooperative_agricole CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;\n"
        "CREATE USER IF NOT EXISTS 'coop_user'@'localhost' IDENTIFIED BY 'CHANGER_ME';\n"
        "GRANT ALL PRIVILEGES ON cooperative_agricole.* TO 'coop_user'@'localhost';\n"
        "FLUSH PRIVILEGES;"
    ).font.name = "Consolas"

    add_word_heading(doc, "Annexe B — Comptes de démonstration", 1)
    add_word_table(doc, ["Rôle", "Identifiant", "Mot de passe"], [
        ["Gestionnaire", "gestionnaire", "Gestion@2026"],
        ["Magasinier", "magasinier", "Magasin@2026"],
        ["Adhérent", "adh.moussavou", "Adherent@2026"],
        ["Adhérent", "adh.nzamba", "Adherent@2026"],
    ], [4, 6, 6])

    path = OUT / "Duskwood_Rapport.docx"
    doc.save(path)
    return path


def add_ppt_text(slide, text, left, top, width, height, size=20, bold=False, color=INK,
                 align=PP_ALIGN.LEFT, font="Aptos"):
    box = slide.shapes.add_textbox(PptInches(left), PptInches(top), PptInches(width), PptInches(height))
    frame = box.text_frame
    frame.clear()
    frame.margin_left = PptInches(0.05)
    frame.margin_right = PptInches(0.05)
    frame.margin_top = PptInches(0.03)
    frame.margin_bottom = PptInches(0.03)
    p = frame.paragraphs[0]
    p.text = text
    p.alignment = align
    p.font.name = font
    p.font.size = PptPt(size)
    p.font.bold = bold
    p.font.color.rgb = PptRgbColor(*tuple(int(color[i:i+2], 16) for i in (0, 2, 4)))
    return box


def add_ppt_bullets(slide, items, left=1, top=2.1, width=11.2, height=4.7, size=20):
    box = slide.shapes.add_textbox(PptInches(left), PptInches(top), PptInches(width), PptInches(height))
    tf = box.text_frame
    tf.clear()
    tf.word_wrap = True
    for i, item in enumerate(items):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.text = item
        p.level = 0
        p.font.name = "Aptos"
        p.font.size = PptPt(size)
        p.font.color.rgb = PptRgbColor(37, 53, 45)
        p.space_after = PptPt(12)
        p.text = "• " + p.text
    return box


def add_ppt_title(slide, title, section):
    add_ppt_text(slide, section.upper(), 0.8, 0.35, 11.6, 0.3, 10, True, "C99A3B")
    add_ppt_text(slide, title, 0.8, 0.75, 11.6, 0.65, 28, True, "173F32", font="Aptos Display")
    line = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, PptInches(0.8), PptInches(1.48), PptInches(11.6), PptInches(0.04))
    line.fill.solid()
    line.fill.fore_color.rgb = PptRgbColor(201, 154, 59)
    line.line.fill.background()


def generate_ppt():
    prs = Presentation()
    prs.slide_width = PptInches(13.333)
    prs.slide_height = PptInches(7.5)

    # 1 — Titre
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    bg = slide.background.fill
    bg.solid()
    bg.fore_color.rgb = PptRgbColor(23, 63, 50)
    add_ppt_text(slide, "✳", 0.8, 0.55, 1, 0.8, 38, True, "C99A3B")
    add_ppt_text(slide, "DUSKWOOD", 1.65, 0.6, 5.5, 0.5, 18, True, "FFFFFF")
    add_ppt_text(slide, "Gestion d'une\ncoopérative agricole", 0.8, 2.1, 8.8, 1.7, 34, True, "FFFFFF", font="Aptos Display")
    add_ppt_text(slide, "Projet Spring Boot — Thème 17", 0.85, 4.35, 7.5, 0.5, 16, False, "DDBB74")
    add_ppt_text(slide, "Présentation — 15 minutes", 0.85, 5.05, 7.5, 0.5, 16, False, "FFFFFF")

    # 2 — Sommaire
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(246, 247, 242)
    add_ppt_title(slide, "Sommaire", "Plan")
    items = ["Contexte et problématique", "Analyse des besoins", "Architecture et conception", "Démonstration des fonctionnalités", "Règles de gestion", "Sécurité, tests et difficultés", "Conclusion"]
    add_ppt_bullets(slide, items, 1.2, 1.9, 10.8, 4.8, 24)

    # 3 — Contexte
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(246, 247, 242)
    add_ppt_title(slide, "Contexte du projet", "Introduction")
    add_ppt_bullets(slide, ["Une coopérative rassemble plusieurs agriculteurs.", "Les récoltes sont vendues collectivement.", "Les calculs manuels provoquent des erreurs et contestations.", "Objectif : centraliser, automatiser et sécuriser la gestion."], 1.2, 1.9, 10.8, 4.8, 22)

    # 4 — Besoins
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(246, 247, 242)
    add_ppt_title(slide, "Acteurs et fonctionnalités", "Analyse")
    add_ppt_bullets(slide, ["Gestionnaire : administration complète.", "Magasinier : récoltes, stock et intrants.", "Adhérent : livraisons, crédits et revenus.", "F1 à F7 : adhérents, récoltes, stock, intrants, ventes, répartitions, bilan."], 1.2, 1.9, 10.8, 4.8, 21)

    # 5 — Règles
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(246, 247, 242)
    add_ppt_title(slide, "Les trois règles de gestion", "Métier")
    add_ppt_bullets(slide, ["R1 — Revenu réparti au prorata des quantités livrées.", "R2 — Crédit d'intrants déduit du revenu de l'adhérent.", "R3 — Campagne clôturée : aucune saisie supplémentaire."], 1.2, 1.9, 10.8, 4.8, 23)

    # 6 — Architecture
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(246, 247, 242)
    add_ppt_title(slide, "Architecture en couches", "Conception")
    add_ppt_bullets(slide, ["Controller : gestion des requêtes HTTP.", "Service : règles métier et calculs.", "Repository : accès aux données JPA.", "Entity : modèle persistant.", "Thymeleaf : rendu HTML côté serveur."], 1.2, 1.9, 10.8, 4.8, 22)

    # 7 — Modèle
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(246, 247, 242)
    add_ppt_title(slide, "Modèle de données minimal", "Conception")
    add_ppt_bullets(slide, ["Adherent — Parcelle — Culture", "Campagne — Recolte — StockProduit", "Intrant — DistributionIntrant", "Vente — RepartitionRevenu", "Utilisateur — Rôle — JournalAction"], 1.2, 1.9, 10.8, 4.8, 22)

    # 8 — Technologies
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(246, 247, 242)
    add_ppt_title(slide, "Technologies utilisées", "Réalisation")
    add_ppt_bullets(slide, ["Java 17 + Spring Boot 3.5.6", "Spring Security + BCrypt", "Spring Data JPA + MySQL 8", "Thymeleaf + Bootstrap 5.3", "Chart.js + Maven"], 1.2, 1.9, 10.8, 4.8, 23)

    # 9 — Sécurité
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(246, 247, 242)
    add_ppt_title(slide, "Sécurité et gestion des rôles", "Réalisation")
    add_ppt_bullets(slide, ["GESTIONNAIRE : droits complets.", "MAGASINIER : stock, récoltes, intrants.", "ADHERENT : espace personnel uniquement.", "Formulaire de connexion + mots de passe BCrypt.", "Accès refusé affiché sur une page 403."], 1.2, 1.9, 10.8, 4.8, 22)

    # 10 — Démonstration
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(23, 63, 50)
    add_ppt_text(slide, "DÉMONSTRATION", 0.8, 0.5, 11.6, 0.4, 12, True, "C99A3B")
    add_ppt_text(slide, "Connexion → Tableau de bord →\nGestion → Répartition → Bilan", 0.8, 2.0, 11.7, 2.2, 32, True, "FFFFFF", font="Aptos Display")
    add_ppt_text(slide, "Durée conseillée : 5 minutes", 0.85, 5.3, 7.5, 0.5, 18, False, "DDBB74")

    # 11 — Répartition
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(246, 247, 242)
    add_ppt_title(slide, "Calcul de la répartition", "Règles métier")
    add_ppt_bullets(slide, ["Additionner les quantités livrées par culture.", "Additionner les ventes et revenus par culture.", "Calculer la part de chaque adhérent au prorata.", "Soustraire les crédits d'intrants distribués.", "Figer le revenu net lors de la clôture."], 1.2, 1.9, 10.8, 4.8, 21)

    # 12 — Tests
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(246, 247, 242)
    add_ppt_title(slide, "Tests réalisés", "Qualité")
    add_ppt_bullets(slide, ["JUnit 5 + Mockito.", "CampagneService : répartition et clôture.", "IntrantService : stock insuffisant et annulation.", "RecolteService : campagnes ouvertes.", "StockService et VenteService : soldes et montants.", "Commande : mvn test."], 1.2, 1.9, 10.8, 4.8, 21)

    # 13 — Difficultés
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(246, 247, 242)
    add_ppt_title(slide, "Difficultés rencontrées", "Retours d'expérience")
    add_ppt_bullets(slide, ["Règles métier complexes → services dédiés.", "Clôture trop permissive → verrouillage centralisé.", "Stocks à maintenir → contrôles avant chaque opération.", "Droits utilisateur → sécurité Spring Security.", "Interface homogène → fragment Thymeleaf partagé."], 1.2, 1.9, 10.8, 4.8, 21)

    # 14 — Livrables
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(246, 247, 242)
    add_ppt_title(slide, "Livrables du projet", "Conclusion")
    add_ppt_bullets(slide, ["Code source complet sur GitHub.", "Script SQL de création de la base.", "Rapport Word de 5 à 10 pages.", "Présentation PowerPoint de 15 minutes.", "Postman ou captures des principaux scénarios."], 1.2, 1.9, 10.8, 4.8, 22)

    # 15 — Conclusion
    slide = prs.slides.add_slide(prs.slide_layouts[6])
    slide.background.fill.solid(); slide.background.fill.fore_color.rgb = PptRgbColor(23, 63, 50)
    add_ppt_text(slide, "CONCLUSION", 0.8, 0.5, 11.6, 0.4, 12, True, "C99A3B")
    add_ppt_text(slide, "Duskwood transforme une gestion\nmanuelle en système sécurisé et automatisé.", 0.8, 1.9, 11.6, 1.8, 30, True, "FFFFFF", font="Aptos Display")
    add_ppt_text(slide, "Questions & échanges", 0.85, 5.25, 7.5, 0.5, 22, True, "DDBB74")

    path = OUT / "Duskwood_Presentation.pptx"
    prs.save(path)
    return path


if __name__ == "__main__":
    word_path = generate_word()
    ppt_path = generate_ppt()
    print(f"Rapport Word : {word_path}")
    print(f"Présentation PowerPoint : {ppt_path}")
