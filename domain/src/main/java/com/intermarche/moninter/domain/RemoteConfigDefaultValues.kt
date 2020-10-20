package com.intermarche.moninter.domain

val DEBUG_DEFAULT_VALUES = mapOf(Pair("I18N", "{\"product_details_add_to_shopping_list\":\"Test\",\"txt_label_commandes_home\":\"Toutes vos courses commencent ici\",\"benefit_immediate_reduction_percentage_description\":\"Soit %1\$s de remise immédiate jusqu'au %2\$s. Le prix affiché tient compte de la réduction.\",\"benefit_immediate_reduction_percentage_description_without_end_date\":\"Soit %s de remise immédiate. Le prix affiché tient compte de la réduction.\",\"benefit_immediate_reduction_amount_description\":\"Pour l'achat de ce produit jusqu'au %1\$s. Le prix affiché tient compte de la réduction.\",\"benefit_loyalty_card_description\":\"Soit %1\$s en avantage carte pour une commande récupérée avant le %2\$s.\",\"benefit_bundle_discount_percentage_description\":\"Soit %1\$s de remise pour l'achat de %2\$d produits jusqu'au %3\$s.\",\"benefit_bundle_discount_amount_description\":\"Pour l'achat de %1\$d produits jusqu'au %2\$s.\",\"benefit_bundle_discount_unit_description\":\"Soit %1\$s de remise pour l'achat de %2\$d produits jusqu'au %3\$s.\",\"benefit_prospectus_description\":\"Offre valable jusqu'au %s.\",\"currently_benefit_description\":\"Offre valable jusqu'au %s.\",\"good_deal_benefit_description\":\"Pour l'achat de ce produit jusqu'au %1\$s. Le prix affiché tient compte de la réduction.\",\"benefit_immediate_reduction_text\":\"DE REMISE\\nIMMÉDIATE\",\"benefit_loyalty_card_text\":\"EN AVANTAGE CARTE\",\"post_address_intermarche_title\":\"Service client Intermarché\",\"post_address_intermarche\":\"CS61704\\n35517 Cesson Sévigné CEDEX\",\"associate_loyalty_card_title\":\"Associer ma carte\",\"activate_loyalty_card_title\":\"Activer ma carte\",\"loyalty_cta_create_card\":\"Créer ma carte\",\"loyalty_setup_linking_cta\":\"Activer ma carte\",\"loyalty_exceed_error_dialog_message\":\"Le montant du solde crédité sur votre carte de fidélité ne semble pas être à jour. Veuillez re saisir de nouveau le montant fidélité que vous souhaitez utiliser.\",\"loyalty_success_card_activation_page_title\":\"Ma carte de fidélité\",\"loyalty_ls_attach_success_button\":\"Continuer\",\"loyalty_ls_activation_success_button\":\"Voir ma fidélité\",\"loyalty_success_card_activation_title\":\"C’est tout bon !\",\"loyalty_success_card_attach_message\":\"Votre carte de fidélité a bien été activée.\\nL'association de votre carte de fidélité à votre compte digital peut prendre quelques minutes.\",\"loyalty_success_card_activation_message\":\"Votre carte de fidélité a bien été activée.\\nProfitez-en dès maintenant en magasin.\\nVous pouvez à tout moment associer votre carte de fidélité à votre compte pour profiter de tous ses avantages en ligne.\",\"loyalty_success_account_creation_card_attach_message\":\"<![CDATA[Votre carte de fidélité a bien été activée !<br/><br/>Terminez vite votre inscription pour profiter de tous vos avantages en ligne !<br/>Rendez-vous dans votre boîte mail <b>%s</b> pour confirmer la création de compte.<br/>L’association de votre carte de fidélité à votre compte digital peut prendre quelques minutes.<br/>Rendez-vous dans votre espace fidélité pour plus d’informations.]]>\"}"),
                                 Pair("FeatureFlipping", "{\n" +
                                         "  \"features\": [\n" +
                                         "    {\n" +
                                         "      \"id\": \"queueit\",\n" +
                                         "      \"name\": \"Queue It\",\n" +
                                         "      \"isEnabled\": false\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"lucky_cart_game\",\n" +
                                         "      \"name\": \"lucky cart game\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"too_good_to_go\",\n" +
                                         "      \"name\": \"Too good to go\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"too_good_to_go_remote\",\n" +
                                         "      \"name\": \"Too good to go avec remote\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"criteo_flagship\",\n" +
                                         "      \"name\": \"Criteo Flagship\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"datadome\",\n" +
                                         "      \"name\": \"Datadome\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"datadome_user_agent\",\n" +
                                         "      \"name\": \"Datadome user agent\",\n" +
                                         "      \"isEnabled\": false\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"didomi\",\n" +
                                         "      \"name\": \"Didomi\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"jackpot_animation\",\n" +
                                         "      \"name\": \"Animations Jackpot\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"expired_advantages_timeSlot\",\n" +
                                         "      \"name\": \"Avantages expirés\",\n" +
                                         "      \"isEnabled\": false\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"new_itm_connect\",\n" +
                                         "      \"name\": \"ITM Connect V2\",\n" +
                                         "      \"isEnabled\": false\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"chatbot\",\n" +
                                         "      \"name\": \"Chatbot\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"ls_card\",\n" +
                                         "      \"name\": \"Carte LS\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"home_edito_remote\",\n" +
                                         "      \"name\": \"Home edito remote\",\n" +
                                         "      \"isEnabled\": false\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"home_header_remote\",\n" +
                                         "      \"name\": \"Home header remote\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"marketplace\",\n" +
                                         "      \"name\": \"Marketplace\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"app_rating_popup\",\n" +
                                         "      \"name\": \"notation de l'app\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"unavailable_slots\",\n" +
                                         "      \"name\": \"Error Payment timeslot\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"notification_center\",\n" +
                                         "      \"name\": \"centre de notification\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"max_payment_reached\",\n" +
                                         "      \"name\": \"max payement atteint\",\n" +
                                         "      \"isEnabled\": false\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"zoom_product_image\",\n" +
                                         "      \"name\": \"zoom sur le produit\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"exceptional_dates\",\n" +
                                         "      \"name\": \"dates exceptionnelles\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"en_ce_moment\",\n" +
                                         "      \"name\": \"Avantage En ce moment\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"bon_plan\",\n" +
                                         "      \"name\": \"Avantage Bon Plan\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"two_benefits\",\n" +
                                         "      \"name\": \"Deux avantages\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"universes_images\",\n" +
                                         "      \"name\": \"Images des rayon\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"network_error_code_display\",\n" +
                                         "      \"name\": \"Gestion codes retour\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"help_center_v_2\",\n" +
                                         "      \"name\": \"Formulaire de contact V 2\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"lad\",\n" +
                                         "      \"name\": \"lad\",\n" +
                                         "      \"isEnabled\": false\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"display_wording_id\",\n" +
                                         "      \"name\": \"Afficher les IDs des wordings\",\n" +
                                         "      \"isEnabled\": false\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"lot_picnic\",\n" +
                                         "      \"name\": \"Lot picnic\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"nomadism\",\n" +
                                         "      \"name\": \"Nomadisme\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"message_pdv\",\n" +
                                         "      \"name\": \"Message pdv\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"score_innit\",\n" +
                                         "      \"name\": \"score Innit\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                       "    {\n" +
                                         "      \"id\": \"smartconso_qestionnaire\",\n" +
                                         "      \"name\": \"Smart Conso Questionnaire\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"smartconso_qestionnaire_filter\",\n" +
                                         "      \"name\": \"Smart Conso Filtres\",\n" +
                                         "      \"isEnabled\": false\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"smartconso_qestionnaire_beta\",\n" +
                                         "      \"name\": \"Smart Conso Beta\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"consent_management\",\n" +
                                         "      \"name\": \"Gestion des concentements\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"feature_discovery_smart_conso\",\n" +
                                         "      \"name\": \"feature discovery smart conso\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"grammage_units\",\n" +
                                         "      \"name\": \"Unité du Grammage\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"scan_with_light_and_bell\",\n" +
                                         "      \"name\": \"Scan torche + Bip\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"60L_error_management\",\n" +
                                         "      \"name\": \"Gestion erreur 60L\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"faq\",\n" +
                                         "      \"name\": \"FAQ\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"TECH_PEL_means_of_payment\",\n" +
                                         "      \"name\": \"PEL moyen de payment\",\n" +
                                         "      \"isEnabled\": false\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"app_version_status_check\",\n" +
                                         "      \"name\": \"Statut par version\",\n" +
                                         "      \"isEnabled\": false\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"id\": \"usabilla_id\",\n" +
                                         "      \"name\": \"Usabilla - Feedback\",\n" +
                                         "      \"isEnabled\": true\n" +
                                         "    }\n" +
                                         "  ]\n" +
                                         "}"),
                                 Pair("edito", "{\"home\":[{\"template\":\"default\",\"title\":\"Rappel Produit\",\"message\":\"Nous invitons nos client ayant consommé des trucs ayant un numéro de série compris entre 12345678 et 23456789 a ne pas les consommer et a nous les rapporter dans les plus brefs délais.\\n\\nMerci de votre compréhension\\nIntermarché\",\"image\":\"home/warning.png\",\"cta\":\"En savoir plus\",\"link\":\"http://www.intermarche.com\",\"backgroundColor\":\"FFFFFF\",\"backgroundImage\":\"\",\"position\":{\"index\":0,\"from\":\"bottom\"}},{\"template\":\"default\",\"title\":\"Foire aux vins\",\"message\":\"Venez découvrir nos producteurs locaux ce Lundi 18 à partir de 17h dans votre Intermarché\",\"image\":\"\",\"cta\":\"En savoir plus\",\"link\":\"monintermarche://intermarche.com/boutique/PROMOTIONS\",\"backgroundColor\":\"F7F7F7\",\"textColor\":\"FFFFFF\",\"backgroundImage\":\"home/foire_vins.png\",\"position\":{\"index\":3,\"from\":\"top\"}}]}"),
                                 Pair("tooGoodToGo", "[{\"itemId\":\"07323\",\"tgtgId\":\"748s\"},{\"itemId\":\"01539\",\"tgtgId\":\"31904s\"},{\"itemId\":\"02105\",\"tgtgId\":\"706s\"},{\"itemId\":\"07556\",\"tgtgId\":\"58817s\"},{\"itemId\":\"01987\",\"tgtgId\":\"57050s\"},{\"itemId\":\"08178\",\"tgtgId\":\"56921s\"},{\"itemId\":\"50319\",\"tgtgId\":\"56467s\"},{\"itemId\":\"10516\",\"tgtgId\":\"56413s\"},{\"itemId\":\"07925\",\"tgtgId\":\"56276s\"},{\"itemId\":\"06298\",\"tgtgId\":\"56225s\"},{\"itemId\":\"07900\",\"tgtgId\":\"55442s\"},{\"itemId\":\"04178\",\"tgtgId\":\"55083s\"},{\"itemId\":\"05377\",\"tgtgId\":\"54402s\"},{\"itemId\":\"07640\",\"tgtgId\":\"54304s\"},{\"itemId\":\"08254\",\"tgtgId\":\"54293s\"},{\"itemId\":\"12160\",\"tgtgId\":\"54146s\"},{\"itemId\":\"07127\",\"tgtgId\":\"54086s\"},{\"itemId\":\"11251\",\"tgtgId\":\"54008s\"},{\"itemId\":\"09165\",\"tgtgId\":\"53413s\"},{\"itemId\":\"10494\",\"tgtgId\":\"53379s\"},{\"itemId\":\"06541\",\"tgtgId\":\"53144s\"},{\"itemId\":\"12105\",\"tgtgId\":\"52320s\"},{\"itemId\":\"09903\",\"tgtgId\":\"51933s\"},{\"itemId\":\"04150\",\"tgtgId\":\"5128s\"},{\"itemId\":\"10206\",\"tgtgId\":\"51213s\"},{\"itemId\":\"07140\",\"tgtgId\":\"51170s\"},{\"itemId\":\"07134\",\"tgtgId\":\"51117s\"},{\"itemId\":\"04253\",\"tgtgId\":\"50716s\"},{\"itemId\":\"10591\",\"tgtgId\":\"49942s\"},{\"itemId\":\"01166\",\"tgtgId\":\"49917s\"},{\"itemId\":\"07112\",\"tgtgId\":\"48777s\"},{\"itemId\":\"09133\",\"tgtgId\":\"48617s\"},{\"itemId\":\"02260\",\"tgtgId\":\"48454s\"},{\"itemId\":\"01137\",\"tgtgId\":\"48207s\"},{\"itemId\":\"04746\",\"tgtgId\":\"48004s\"},{\"itemId\":\"03392\",\"tgtgId\":\"47963s\"},{\"itemId\":\"08349\",\"tgtgId\":\"47957s\"},{\"itemId\":\"pfrai\",\"tgtgId\":\"47172s\"},{\"itemId\":\"09606\",\"tgtgId\":\"46942s\"},{\"itemId\":\"50160\",\"tgtgId\":\"46927s\"},{\"itemId\":\"01780\",\"tgtgId\":\"46580s\"},{\"itemId\":\"50333\",\"tgtgId\":\"46362s\"},{\"itemId\":\"12151\",\"tgtgId\":\"46072s\"},{\"itemId\":\"09160\",\"tgtgId\":\"46061s\"},{\"itemId\":\"01123\",\"tgtgId\":\"45814s\"},{\"itemId\":\"07470\",\"tgtgId\":\"45329s\"},{\"itemId\":\"01182\",\"tgtgId\":\"45318s\"},{\"itemId\":\"07151\",\"tgtgId\":\"45307s\"},{\"itemId\":\"01936\",\"tgtgId\":\"45294s\"},{\"itemId\":\"01158\",\"tgtgId\":\"45292s\"},{\"itemId\":\"07555\",\"tgtgId\":\"45288s\"},{\"itemId\":\"06607\",\"tgtgId\":\"44830s\"},{\"itemId\":\"08091\",\"tgtgId\":\"43203s\"},{\"itemId\":\"05100\",\"tgtgId\":\"42522s\"},{\"itemId\":\"10192\",\"tgtgId\":\"42514s\"},{\"itemId\":\"02121\",\"tgtgId\":\"42507s\"},{\"itemId\":\"07203\",\"tgtgId\":\"42468s\"},{\"itemId\":\"07152\",\"tgtgId\":\"42330s\"},{\"itemId\":\"06269\",\"tgtgId\":\"41891s\"},{\"itemId\":\"06816\",\"tgtgId\":\"41773s\"},{\"itemId\":\"01565\",\"tgtgId\":\"41213s\"},{\"itemId\":\"12156\",\"tgtgId\":\"41073s\"},{\"itemId\":\"08193\",\"tgtgId\":\"40455s\"},{\"itemId\":\"02587\",\"tgtgId\":\"39520s\"},{\"itemId\":\"01575\",\"tgtgId\":\"38929s\"},{\"itemId\":\"01248\",\"tgtgId\":\"38632s\"},{\"itemId\":\"03588\",\"tgtgId\":\"38510s\"},{\"itemId\":\"01929\",\"tgtgId\":\"38051s\"},{\"itemId\":\"50332\",\"tgtgId\":\"37529s\"},{\"itemId\":\"12169\",\"tgtgId\":\"37515s\"},{\"itemId\":\"07319\",\"tgtgId\":\"37439s\"},{\"itemId\":\"10409\",\"tgtgId\":\"37423s\"},{\"itemId\":\"10146\",\"tgtgId\":\"37411s\"},{\"itemId\":\"08486\",\"tgtgId\":\"37266s\"},{\"itemId\":\"01926\",\"tgtgId\":\"37216s\"},{\"itemId\":\"02151\",\"tgtgId\":\"37204s\"},{\"itemId\":\"10622\",\"tgtgId\":\"37181s\"},{\"itemId\":\"01138\",\"tgtgId\":\"37102s\"},{\"itemId\":\"07429\",\"tgtgId\":\"37101s\"},{\"itemId\":\"01493\",\"tgtgId\":\"37077s\"},{\"itemId\":\"01355\",\"tgtgId\":\"36905s\"},{\"itemId\":\"03308\",\"tgtgId\":\"36652s\"},{\"itemId\":\"09468\",\"tgtgId\":\"36121s\"},{\"itemId\":\"11745\",\"tgtgId\":\"36093s\"},{\"itemId\":\"04985\",\"tgtgId\":\"36014s\"},{\"itemId\":\"09322\",\"tgtgId\":\"35918s\"},{\"itemId\":\"03725\",\"tgtgId\":\"35753s\"},{\"itemId\":\"02823\",\"tgtgId\":\"35650s\"},{\"itemId\":\"02126\",\"tgtgId\":\"35646s\"},{\"itemId\":\"07027\",\"tgtgId\":\"35557s\"},{\"itemId\":\"06655\",\"tgtgId\":\"35319s\"},{\"itemId\":\"11296\",\"tgtgId\":\"35303s\"},{\"itemId\":\"08175\",\"tgtgId\":\"35238s\"},{\"itemId\":\"02823\",\"tgtgId\":\"35051s\"},{\"itemId\":\"06129\",\"tgtgId\":\"34642s\"},{\"itemId\":\"06575\",\"tgtgId\":\"34458s\"},{\"itemId\":\"50141\",\"tgtgId\":\"34400s\"},{\"itemId\":\"04864\",\"tgtgId\":\"34005s\"},{\"itemId\":\"08104\",\"tgtgId\":\"33987s\"},{\"itemId\":\"03405\",\"tgtgId\":\"33834s\"},{\"itemId\":\"06182\",\"tgtgId\":\"33491s\"},{\"itemId\":\"02320\",\"tgtgId\":\"33489s\"},{\"itemId\":\"01523\",\"tgtgId\":\"33487s\"},{\"itemId\":\"07340\",\"tgtgId\":\"33088s\"},{\"itemId\":\"08260\",\"tgtgId\":\"33047s\"},{\"itemId\":\"07480\",\"tgtgId\":\"33024s\"},{\"itemId\":\"08177\",\"tgtgId\":\"328s\"},{\"itemId\":\"04216\",\"tgtgId\":\"32733s\"},{\"itemId\":\"07133\",\"tgtgId\":\"32682s\"},{\"itemId\":\"05562\",\"tgtgId\":\"32681s\"},{\"itemId\":\"05355\",\"tgtgId\":\"32653s\"},{\"itemId\":\"01011\",\"tgtgId\":\"32550s\"},{\"itemId\":\"07122\",\"tgtgId\":\"32546s\"},{\"itemId\":\"03102\",\"tgtgId\":\"32366s\"},{\"itemId\":\"50374\",\"tgtgId\":\"32353s\"},{\"itemId\":\"07585\",\"tgtgId\":\"32223s\"},{\"itemId\":\"06679\",\"tgtgId\":\"32205s\"},{\"itemId\":\"03594\",\"tgtgId\":\"32105s\"},{\"itemId\":\"50331\",\"tgtgId\":\"32083s\"},{\"itemId\":\"02353\",\"tgtgId\":\"31910s\"},{\"itemId\":\"06146\",\"tgtgId\":\"31696s\"},{\"itemId\":\"03082\",\"tgtgId\":\"31669s\"},{\"itemId\":\"01152\",\"tgtgId\":\"31543s\"},{\"itemId\":\"06878\",\"tgtgId\":\"31471s\"},{\"itemId\":\"06583\",\"tgtgId\":\"31153s\"},{\"itemId\":\"07493\",\"tgtgId\":\"29514s\"},{\"itemId\":\"07443\",\"tgtgId\":\"29366s\"},{\"itemId\":\"06059\",\"tgtgId\":\"29104s\"},{\"itemId\":\"10123\",\"tgtgId\":\"188s\"}]"),
                                 Pair("faq", "{\n" +
                                         "  \"FAQ\": [\n" +
                                         "    {\n" +
                                         "      \"label\": \"Mon score avec Innit\",\n" +
                                         "      \"picto\": \"innit-logo-green.png\",\n" +
                                         "      \"key\": \"innit\",\n" +
                                         "      \"entries\": [\n" +
                                         "        {\n" +
                                         "          \"type\": \"question\",\n" +
                                         "          \"label\": \"Qu'est-ce que c'est le score Innit ?\",\n" +
                                         "          \"values\": [\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"Le score Innit est une évaluation, indépendante, de la qualité nutritionnelle des produits alimentaires. Intermarché, associé à la start-up Innit, propose ce nouveau service pour vous aider à mieux choisir les produits qui vous conviennent.\"\n" +
                                         "            }\n" +
                                         "          ]\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"type\": \"question\",\n" +
                                         "          \"label\": \"Comment marche ce score ?\",\n" +
                                         "          \"values\": [\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"Le score Innit vous propose une note sur une majorité de produits alimentaires pour vous aider à mieux choisir. Calculée sur 100,  la note prend en compte les valeurs nutritionnelles du produit (sur 60 points), la présence d'additifs (30 points) et la certification bio (10 points). Vous l'aurez compris, plus la note est haute, meilleur est le produit sur l'ensemble des critères considérés.\"\n" +
                                         "            }\n" +
                                         "          ]\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"type\": \"question\",\n" +
                                         "          \"label\": \"Comment se repérer ?\",\n" +
                                         "          \"values\": [\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"Grâce aux codes couleur du score Innit, vous pouvez, en un clin d’œil, identifier les produits les mieux notés.\"\n" +
                                         "            },\n" +
                                         "            {\n" +
                                         "              \"type\": \"image\",\n" +
                                         "              \"value\": \"echelleScoreInnit.png\",\n" +
                                         "              \"accessibility\": \"Echelle des scores Innit : de 80 à 100 c'est très bon, de 60 à 80 c'est bon, de 40 à 60 c'est okay, de 20 à 40 c'est médiocre, de 0 à 20 c'est mauvais.\",\n" +
                                         "              \"height\": 227\n" +
                                         "            }\n" +
                                         "          ]\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"type\": \"question\",\n" +
                                         "          \"label\": \"Qui est Innit ?\",\n" +
                                         "          \"values\": [\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"Innit est une start-up réunissant des experts en technologie digitale appliquée à l’alimentation. Son ambition ? Simplifier la recherche, la comparaison et la lecture des informations que vous pouvez trouver sur les produits alimentaires, pour vous aider à mieux choisir et à mieux consommer.\\n\\nEn s’appuyant sur des recommandations scientifiques et un comité composé d’experts indépendants, Innit a développé un score qui permet d'évaluer les produits sur trois axes : la composition nutritionnelle, la présence et la nature des additifs, la certification bio.\"\n" +
                                         "            },\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"En savoir plus sur notre partenaire Innit.\",\n" +
                                         "              \"action\": {\n" +
                                         "                \"type\": \"redirection\",\n" +
                                         "                \"value\": \"https://www.innit.fr/\"\n" +
                                         "              }\n" +
                                         "            }\n" +
                                         "          ]\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"type\": \"question\",\n" +
                                         "          \"label\": \"Pourquoi le critère bio est-il inclus dans l'évaluation du score Innit ?\",\n" +
                                         "          \"values\": [\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"Pour compléter le score  Innit, les produits certifiés BIO (labels français et/ou européens) sont valorisés à hauteur de 10% de la note globale.\\nLe Comité scientifique intègre la dimension BIO dans le calcul du score standard Innit pour encourager une alimentation plus vertueuse pour la santé et l'environnement conformément aux recommandations de santé publique.\\nEn effet, d'après un récent avis du Haut conseil de santé publique, le Bio est un mode de production permettant de limiter l’exposition aux pesticides*. Les nouvelles recommandations du PNNS (Programme National Nutrition Santé),  encouragent également à privilégier les fruits, légumes, légumes secs ou féculents complets bio quand cela est possible**. Enfin, des études récentes ont montré que certains produits bio présentent de réels atouts nutritionnels (par exemple un lait bio plus riche en oméga 3).***\\nNéanmoins, le Comité scientifique considère que le  Bio est et doit demeurer un choix individuel à la fois alimentaire, environnemental et sociétal.\\nC'est pourquoi le critère bio peut-être désactivé lors de la création de votre profil de préférences pour le score Innit personnalisé.\"\n" +
                                         "            },\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"* Haut conseil de santé publique (avis de février 2017)\"\n" +
                                         "            },\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"** https://www.mangerbouger.fr/Les-recommandations/\",\n" +
                                         "              \"action\": {\n" +
                                         "                \"type\": \"redirection\",\n" +
                                         "                \"value\": \"https://www.mangerbouger.fr/Les-recommandations/\"\n" +
                                         "              }\n" +
                                         "            },\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"*** https://research.ncl.ac.uk/nefg/QOF/crops/page.php?LAN=FR\",\n" +
                                         "              \"action\": {\n" +
                                         "                \"type\": \"redirection\",\n" +
                                         "                \"value\": \"https://research.ncl.ac.uk/nefg/QOF/crops/page.php?LAN=FR\"\n" +
                                         "              }\n" +
                                         "            },\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"https://www.ncbi.nlm.nih.gov/pubmed/26878105\",\n" +
                                         "              \"action\": {\n" +
                                         "                \"type\": \"redirection\",\n" +
                                         "                \"value\": \"https://www.ncbi.nlm.nih.gov/pubmed/26878105\"\n" +
                                         "              }\n" +
                                         "            }\n" +
                                         "          ]\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"type\": \"question\",\n" +
                                         "          \"label\": \"D'où viennent les données utilisées par Innit pour calculer le score d'un produit ?\",\n" +
                                         "          \"values\": [\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"Innit utilise les données qui sont mises à disposition par le site ou l'application proposant le produit .\\n\\nCes données sont, pour la grande majorité, des informations publiques, obligatoires, fournies par le fabriquant du produit et transmises au site ou à l'application.\\n\\nCependant certaines données, pourtant présentes sur l'étiquette du produit, mais non obligatoires, ne sont pas digitalisées. Ces données ne sont donc pas disponibles sur le site ou l'application . Dans ce cas,  Innit ne peut pas en tenir compte dans le calcul du score.\"\n" +
                                         "            }\n" +
                                         "          ]\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"type\": \"question\",\n" +
                                         "          \"label\": \"J'ai repéré une erreur sur le score d'un produit\",\n" +
                                         "          \"values\": [\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"Malgré les multiples contrôles et les systèmes de vérification fréquents mis en place par Innit, il est possible qu’une erreur non repérée puisse fausser le score.\\n\\nSi vous détectez une erreur sur le score d'un produit, vous pouvez contacter Innit par mail à l'adresse suivante : questions@innit.com. Innit s’engage à vérifier et à corriger ces potentielles erreurs dans les plus brefs délais.\\n\\nSi l'erreur détectée concerne une donnée d'un produit, les équipes Innit remontent l'information au site ou à l'application afin que la correction puisse être effectuée en collaboration avec le fabricant.\"\n" +
                                         "            },\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"Contacter Innit.\",\n" +
                                         "              \"action\": {\n" +
                                         "                \"type\": \"email\",\n" +
                                         "                \"value\": \"questions@innit.com\"\n" +
                                         "              }\n" +
                                         "            }\n" +
                                         "          ]\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"type\": \"question\",\n" +
                                         "          \"label\": \"Je souhaite contacter Innit\",\n" +
                                         "          \"values\": [\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \"Vous pouvez contacter Innit par mail, à l'adresse suivante :\"\n" +
                                         "            },\n" +
                                         "            {\n" +
                                         "              \"type\": \"text\",\n" +
                                         "              \"value\": \" questions@innit.com.\",\n" +
                                         "              \"action\": {\n" +
                                         "                \"type\": \"email\",\n" +
                                         "                \"value\": \"questions@innit.com\"\n" +
                                         "              }\n" +
                                         "            }\n" +
                                         "          ]\n" +
                                         "        }\n" +
                                         "      ]\n" +
                                         "    }\n" +
                                         "  ]\n" +
                                         "}"),
                                 Pair("scoreInnitLevels", "{\n" +
                                         "  \"levels\": [\n" +
                                         "    {\n" +
                                         "      \"key\": \"badMatch\",\n" +
                                         "      \"color\": \"#CF0000\",\n" +
                                         "      \"min\": 0,\n" +
                                         "      \"max\": 19,\n" +
                                         "      \"labelHeader\": \"Très faible\",\n" +
                                         "      \"labelDescription\": \"Très faible\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"key\": \"weakMatch\",\n" +
                                         "      \"color\": \"#F45E21\",\n" +
                                         "      \"min\": 20,\n" +
                                         "      \"max\": 39,\n" +
                                         "      \"labelHeader\": \"Faible\",\n" +
                                         "      \"labelDescription\": \"Faible\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"key\": \"okayMatch\",\n" +
                                         "      \"color\": \"#FFBD24\",\n" +
                                         "      \"min\": 40,\n" +
                                         "      \"max\": 59,\n" +
                                         "      \"labelHeader\": \"Correct\",\n" +
                                         "      \"labelDescription\": \"Correct\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"key\": \"goodMatch\",\n" +
                                         "      \"color\": \"#26A509\",\n" +
                                         "      \"min\": 60,\n" +
                                         "      \"max\": 79,\n" +
                                         "      \"labelHeader\": \"Bon\",\n" +
                                         "      \"labelDescription\": \"Bon\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"key\": \"excellentMatch\",\n" +
                                         "      \"color\": \"#1F6C0D\",\n" +
                                         "      \"min\": 80,\n" +
                                         "      \"max\": 100,\n" +
                                         "      \"labelHeader\": \"Très bon\",\n" +
                                         "      \"labelDescription\": \"Très bon\"\n" +
                                         "    }\n" +
                                         "  ],\n" +
                                         "  \"additiveLevels\": [\n" +
                                         "    {\n" +
                                         "      \"key\": \"safe\",\n" +
                                         "      \"color\": \"#26A509\",\n" +
                                         "      \"labelHeader\": \"Acceptable\",\n" +
                                         "      \"labelHeaderPlural\": \"Acceptables\",\n" +
                                         "      \"labelDescription\": \"\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"key\": \"low\",\n" +
                                         "      \"color\": \"#FFBD24\",\n" +
                                         "      \"labelHeader\": \"Tolérable\",\n" +
                                         "      \"labelHeaderPlural\": \"Tolérables\",\n" +
                                         "      \"labelDescription\": \"Vigilance pour certaines populations\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"key\": \"moderate\",\n" +
                                         "      \"color\": \"#F45E21\",\n" +
                                         "      \"labelHeader\": \"Peu recommandable\",\n" +
                                         "      \"labelHeaderPlural\": \"Peu recommandables\",\n" +
                                         "      \"labelDescription\": \"\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"key\": \"high\",\n" +
                                         "      \"color\": \"#CF0000\",\n" +
                                         "      \"labelHeader\": \"À éviter\",\n" +
                                         "      \"labelDescription\": \"\"\n" +
                                         "    }\n" +
                                         "  ],\n" +
                                         "  \"chips\": [\n" +
                                         "    {\n" +
                                         "      \"key\": \"bad\",\n" +
                                         "      \"color\": \"#CF0000\",\n" +
                                         "      \"labelHeader\": \"Mauvais\",\n" +
                                         "      \"labelDescription\": \"La teneur dépasse les préconisations communément admises\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"key\": \"weak\",\n" +
                                         "      \"color\": \"#F45E21\",\n" +
                                         "      \"labelHeader\": \"Médiocre\",\n" +
                                         "      \"labelDescription\": \"La teneur en ce nutriment se rapproche des limites recommandées et demande une attention particulière en fonction des portions et de la fréquence de consommation.\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"key\": \"ok\",\n" +
                                         "      \"color\": \"#FFBD24\",\n" +
                                         "      \"labelHeader\": \"Moyen\",\n" +
                                         "      \"labelDescription\": \"La teneur en ce nutriment se situe dans une tranche moyenne entre les seuils maximaux et minimaux recommandés. Veillez toutefois à adapter la consommation de ce produit en fonction de vos autres apports journaliers.\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"key\": \"insignificant\",\n" +
                                         "      \"color\": \"#9B9B9B\",\n" +
                                         "      \"labelHeader\": \"Présence (non-significative)\",\n" +
                                         "      \"labelDescription\": \"Ce nutriment est intéressant, mais sa teneur est inférieure aux valeurs permettant d’identifier le produit comme une bonne ou excellente source pour ce nutriment.\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"key\": \"good\",\n" +
                                         "      \"color\": \"#26A509\",\n" +
                                         "      \"labelHeader\": \"Bon\",\n" +
                                         "      \"labelDescription\": \"La teneur en ce nutriment est bonne\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"key\": \"excellent\",\n" +
                                         "      \"color\": \"#1F6C0D\",\n" +
                                         "      \"labelHeader\": \"Excellent\",\n" +
                                         "      \"labelDescription\": \"La teneur en ce nutriment est excellente\"\n" +
                                         "    }\n" +
                                         "  ]\n" +
                                         "}"),
                                 Pair("AppStatus","{\n" +
                                         "  \"maintenance\": {\n" +
                                         "    \"title\": \"L’APPLICATION EST EN MAINTENANCE\",\n" +
                                         "    \"message\": \"Nos équipes travaillent à vous fournir la meilleure expérience de courses. Revenez nous voir un peu plus tard !\",\n" +
                                         "    \"buttons\": [\n" +
                                         "      {\n" +
                                         "        \"type\": \"QUIT\",\n" +
                                         "        \"label\": \"Fermer\"\n" +
                                         "      }\n" +
                                         "    ]\n" +
                                         "  },\n" +
                                         "  \"deprecated\": {\n" +
                                         "    \"title\": \"DU NOUVEAU SUR VOTRE APPLI !\",\n" +
                                         "    \"message\": \"Une nouvelle version de votre application vous attend. Mettez-la à jour pour en profiter. Bonnes courses sur l'application Intermarché.\",\n" +
                                         "    \"buttons\": [\n" +
                                         "      {\n" +
                                         "        \"type\": \"QUIT\",\n" +
                                         "        \"label\": \"Quitter\"\n" +
                                         "      },\n" +
                                         "      {\n" +
                                         "        \"type\": \"CANCEL\",\n" +
                                         "        \"label\": \"Annuler\"\n" +
                                         "      },\n" +
                                         "      {\n" +
                                         "        \"type\": \"LINK\",\n" +
                                         "        \"label\": \"Mettre à jour\",\n" +
                                         "        \"value\": \"https://play.google.com/store/apps/details?id=fr.stime.mcommerce\"\n" +
                                         "      }\n" +
                                         "    ]\n" +
                                         "  },\n" +
                                         "  \"blocked\": {\n" +
                                         "    \"title\": \"VOTRE APPLICATION INTERMARCHE ÉVOLUE !\",\n" +
                                         "    \"message\": \"Une nouvelle version est à présent disponible. Téléchargez-la pour continuer à découvrir de nouvelles fonctionnalités et faire vos courses.\",\n" +
                                         "    \"buttons\": [\n" +
                                         "      {\n" +
                                         "        \"type\": \"QUIT\",\n" +
                                         "        \"label\": \"Quitter\"\n" +
                                         "      },\n" +
                                         "      {\n" +
                                         "        \"type\": \"CANCEL\",\n" +
                                         "        \"label\": \"Annuler\"\n" +
                                         "      },\n" +
                                         "      {\n" +
                                         "        \"type\": \"LINK\",\n" +
                                         "        \"label\": \"Mettre à jour\",\n" +
                                         "        \"value\": \"https://play.google.com/store/apps/details?id=fr.stime.mcommerce\"\n" +
                                         "      }\n" +
                                         "    ]\n" +
                                         "  }\n" +
                                         "}"),
                                 Pair("questionnaireSES","{\n" +
                                         "  \"questionnaireId\": 0,\n" +
                                         "  \"questionnaireLabel\": \"Smart’Conso\",\n" +
                                         "  \"description\": \"Questionnaire de Préférences\",\n" +
                                         "  \"questionnaireType\": \"SES\",\n" +
                                         "  \"referential\": {\n" +
                                         "    \"themes\": [\n" +
                                         "      {\n" +
                                         "        \"id\": 0,\n" +
                                         "        \"value\": \"Faisons votre connaissance\",\n" +
                                         "        \"color\": \"#E68F18\",\n" +
                                         "        \"description\": \"quo erat nemo fere senior temporibus illis, nemo prudentior.\"\n" +
                                         "      },\n" +
                                         "      {\n" +
                                         "        \"id\": 1,\n" +
                                         "        \"value\": \"Dans votre assiette\",\n" +
                                         "        \"color\": \"#9B1437\",\n" +
                                         "        \"description\": \"quo erat nemo fere senior temporibus illis, nemo prudentior.\"\n" +
                                         "      },\n" +
                                         "      {\n" +
                                         "        \"id\": 2,\n" +
                                         "        \"value\": \"Vos valeurs\",\n" +
                                         "        \"color\": \"#4D963A\",\n" +
                                         "        \"description\": \"quo erat nemo fere senior temporibus illis, nemo prudentior.\"\n" +
                                         "      }\n" +
                                         "    ],\n" +
                                         "    \"responseTypes\": [\n" +
                                         "      {\n" +
                                         "        \"id\": 0,\n" +
                                         "        \"value\": \"SINGLE_SELECT\"\n" +
                                         "      },\n" +
                                         "      {\n" +
                                         "        \"id\": 1,\n" +
                                         "        \"value\": \"MULTI_SELECT\"\n" +
                                         "      },\n" +
                                         "      {\n" +
                                         "        \"id\": 2,\n" +
                                         "        \"value\": \"NUMERIC\"\n" +
                                         "      }\n" +
                                         "    ]\n" +
                                         "  },\n" +
                                         "  \"questions\": [\n" +
                                         "    {\n" +
                                         "      \"questionId\": 0,\n" +
                                         "      \"questionLabel\": \"Vous êtes nés en *\",\n" +
                                         "      \"responseTypeId\": 2,\n" +
                                         "      \"themeId\": 0,\n" +
                                         "      \"styleId\": \"datePicker\",\n" +
                                         "      \"mandatory\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 1,\n" +
                                         "      \"questionLabel\": \"Vous êtes  *\",\n" +
                                         "      \"responseTypeId\": 0,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 0,\n" +
                                         "          \"suggestion\": \"Une femme\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 1,\n" +
                                         "          \"suggestion\": \"Un homme\"\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 0,\n" +
                                         "      \"styleId\": \"collection\",\n" +
                                         "      \"mandatory\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 2,\n" +
                                         "      \"questionLabel\": \"Lorsque c’est possible, vous choisissez plutôt des produits bio *\",\n" +
                                         "      \"responseTypeId\": 0,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 2,\n" +
                                         "          \"suggestion\": \"Oui\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 3,\n" +
                                         "          \"suggestion\": \"Non\"\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 1,\n" +
                                         "      \"styleId\": \"radio\",\n" +
                                         "      \"mandatory\": true\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 3,\n" +
                                         "      \"questionLabel\": \"Dans vos habitudes alimentaires, vous êtes plutôt :  \",\n" +
                                         "      \"responseTypeId\": 0,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 4,\n" +
                                         "          \"suggestion\": \"Flexitarien (peu de viande)\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 5,\n" +
                                         "          \"suggestion\": \"Végétarien (pas de viande)\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 6,\n" +
                                         "          \"suggestion\": \"Végétalien (pas de produits animaux)\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 7,\n" +
                                         "          \"suggestion\": \"Aucune\",\n" +
                                         "          \"exclusive\": true\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 1,\n" +
                                         "      \"styleId\": \"radio\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 4,\n" +
                                         "      \"questionLabel\": \"En général, vous adaptez votre alimentation à :\",\n" +
                                         "      \"responseTypeId\": 1,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 8,\n" +
                                         "          \"suggestion\": \"Une digestion difficile\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 9,\n" +
                                         "          \"suggestion\": \"Un transit difficile\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 10,\n" +
                                         "          \"suggestion\": \"Une surveillance de poids\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 11,\n" +
                                         "          \"suggestion\": \"Aucun\",\n" +
                                         "          \"exclusive\": true\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 1,\n" +
                                         "      \"styleId\": \"checkbox\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 5,\n" +
                                         "      \"questionLabel\": \"Vous adaptez votre alimentation à une pratique sportive régulière :\",\n" +
                                         "      \"responseTypeId\": 0,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 2,\n" +
                                         "          \"suggestion\": \"Oui\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 3,\n" +
                                         "          \"suggestion\": \"Non\"\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 1,\n" +
                                         "      \"styleId\": \"radio\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 6,\n" +
                                         "      \"questionLabel\": \"Vous favorisez plutôt des produits dont les ingrédients contiennent :\",\n" +
                                         "      \"responseTypeId\": 1,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 12,\n" +
                                         "          \"suggestion\": \"Peu de matières grasses saturées\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 13,\n" +
                                         "          \"suggestion\": \"Peu de sel\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 14,\n" +
                                         "          \"suggestion\": \"Peu ou pas de sucre\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 15,\n" +
                                         "          \"suggestion\": \"Pas de porc\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 16,\n" +
                                         "          \"suggestion\": \"Un bon apport en protéines\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 11,\n" +
                                         "          \"suggestion\": \"Aucun\",\n" +
                                         "          \"exclusive\": true\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 1,\n" +
                                         "      \"styleId\": \"checkbox\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 7,\n" +
                                         "      \"questionLabel\": \"Parmi ces aliments, vous souhaitez éviter :\",\n" +
                                         "      \"responseTypeId\": 1,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 17,\n" +
                                         "          \"suggestion\": \"Les oeufs\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 18,\n" +
                                         "          \"suggestion\": \"Le poisson\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 19,\n" +
                                         "          \"suggestion\": \"Les crustacés\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 20,\n" +
                                         "          \"suggestion\": \"Les mollusques\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 11,\n" +
                                         "          \"suggestion\": \"Aucun\",\n" +
                                         "          \"exclusive\": true\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 1,\n" +
                                         "      \"styleId\": \"checkbox\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 8,\n" +
                                         "      \"questionLabel\": \"Dans cette liste, vous souhaitez éviter :\",\n" +
                                         "      \"responseTypeId\": 1,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 21,\n" +
                                         "          \"suggestion\": \"Le gluten\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 22,\n" +
                                         "          \"suggestion\": \"Le lait et le lactose\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 23,\n" +
                                         "          \"suggestion\": \"Les arachides\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 24,\n" +
                                         "          \"suggestion\": \"Le soja\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 25,\n" +
                                         "          \"suggestion\": \"Les fruits à coques\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 11,\n" +
                                         "          \"suggestion\": \"Aucun\",\n" +
                                         "          \"exclusive\": true\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 1,\n" +
                                         "      \"styleId\": \"checkbox\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 9,\n" +
                                         "      \"questionLabel\": \"Dans cette liste, vous souhaitez éviter :\",\n" +
                                         "      \"responseTypeId\": 1,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 26,\n" +
                                         "          \"suggestion\": \"Le céleri\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 27,\n" +
                                         "          \"suggestion\": \"La moutarde\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 28,\n" +
                                         "          \"suggestion\": \"Les graines de sésame\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 29,\n" +
                                         "          \"suggestion\": \"Le lupin\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 30,\n" +
                                         "          \"suggestion\": \"Les sulfites et les anhydrides sulfureux\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 11,\n" +
                                         "          \"suggestion\": \"Aucun\",\n" +
                                         "          \"exclusive\": true\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 1,\n" +
                                         "      \"styleId\": \"checkbox\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 10,\n" +
                                         "      \"questionLabel\": \"Vous souhaitez que soient mis en avant :\",\n" +
                                         "      \"responseTypeId\": 1,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 31,\n" +
                                         "          \"suggestion\": \"Les produits Halal\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 32,\n" +
                                         "          \"suggestion\": \"Les produits Kascher\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 11,\n" +
                                         "          \"suggestion\": \"Aucun\",\n" +
                                         "          \"exclusive\": true\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 1,\n" +
                                         "      \"styleId\": \"checkbox\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 11,\n" +
                                         "      \"questionLabel\": \"Vous cherchez plutôt des produits :\",\n" +
                                         "      \"responseTypeId\": 1,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 33,\n" +
                                         "          \"suggestion\": \"Français\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 34,\n" +
                                         "          \"suggestion\": \"Réduisant l’impact sur l’environnement\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 35,\n" +
                                         "          \"suggestion\": \"Issus du commerce équitable\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 36,\n" +
                                         "          \"suggestion\": \"Respectueux du bien-être animal\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 11,\n" +
                                         "          \"suggestion\": \"Aucun\",\n" +
                                         "          \"exclusive\": true\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 2,\n" +
                                         "      \"styleId\": \"checkbox\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 12,\n" +
                                         "      \"questionLabel\": \"Vous cherchez plutôt des produits sans additifs, sans conservateurs, sans colorants, et sans substances controversées (OGM, pesticides, antibiotiques) :\",\n" +
                                         "      \"responseTypeId\": 0,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 2,\n" +
                                         "          \"suggestion\": \"Oui\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 3,\n" +
                                         "          \"suggestion\": \"Non\"\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 2,\n" +
                                         "      \"styleId\": \"collection\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 13,\n" +
                                         "      \"questionLabel\": \"Parmi ces mentions, lesquelles sont importantes pour vous :\",\n" +
                                         "      \"responseTypeId\": 1,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 37,\n" +
                                         "          \"suggestion\": \"NutriScore\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 38,\n" +
                                         "          \"suggestion\": \"Zéro Résidu de Pesticides (ZRP)\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 39,\n" +
                                         "          \"suggestion\": \"Label Rouge\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 40,\n" +
                                         "          \"suggestion\": \"Bleu Blanc Cœur\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 41,\n" +
                                         "          \"suggestion\": \"100% pur jus\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 7,\n" +
                                         "          \"suggestion\": \"Aucune\",\n" +
                                         "          \"exclusive\": true\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 2,\n" +
                                         "      \"styleId\": \"checkbox\"\n" +
                                         "    },\n" +
                                         "    {\n" +
                                         "      \"questionId\": 14,\n" +
                                         "      \"questionLabel\": \"Quand vous choisissez un produit, vous faites particulièrement attention à :\",\n" +
                                         "      \"responseTypeId\": 0,\n" +
                                         "      \"suggestions\": [\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 42,\n" +
                                         "          \"suggestion\": \"Ses valeurs nutritionnelles\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 43,\n" +
                                         "          \"suggestion\": \"Son impact sur l’environnement et la société\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 44,\n" +
                                         "          \"suggestion\": \"Les deux\"\n" +
                                         "        },\n" +
                                         "        {\n" +
                                         "          \"suggestionId\": 11,\n" +
                                         "          \"suggestion\": \"Aucun\",\n" +
                                         "          \"exclusive\": true\n" +
                                         "        }\n" +
                                         "      ],\n" +
                                         "      \"themeId\": 2,\n" +
                                         "      \"styleId\": \"radio\"\n" +
                                         "    }\n" +
                                         "  ]\n" +
                                         "}" ))

val RELEASE_DEFAULT_VALUES = mapOf(Pair("I18N", "{\"product_details_add_to_shopping_list\":\"Test\",\"txt_label_commandes_home\":\"Toutes vos courses commencent ici\",\"benefit_immediate_reduction_percentage_description\":\"Soit %1\$s de remise immédiate jusqu'au %2\$s. Le prix affiché tient compte de la réduction.\",\"benefit_immediate_reduction_percentage_description_without_end_date\":\"Soit %s de remise immédiate. Le prix affiché tient compte de la réduction.\",\"benefit_immediate_reduction_amount_description\":\"Pour l'achat de ce produit jusqu'au %1\$s. Le prix affiché tient compte de la réduction.\",\"benefit_loyalty_card_description\":\"Soit %1\$s en avantage carte pour une commande récupérée avant le %2\$s.\",\"benefit_bundle_discount_percentage_description\":\"Soit %1\$s de remise pour l'achat de %2\$d produits jusqu'au %3\$s.\",\"benefit_bundle_discount_amount_description\":\"Pour l'achat de %1\$d produits jusqu'au %2\$s.\",\"benefit_bundle_discount_unit_description\":\"Soit %1\$s de remise pour l'achat de %2\$d produits jusqu'au %3\$s.\",\"benefit_prospectus_description\":\"Offre valable jusqu'au %s.\",\"currently_benefit_description\":\"Offre valable jusqu'au %s.\",\"good_deal_benefit_description\":\"Pour l'achat de ce produit jusqu'au %1\$s. Le prix affiché tient compte de la réduction.\",\"benefit_immediate_reduction_text\":\"DE REMISE\\nIMMÉDIATE\",\"benefit_loyalty_card_text\":\"EN AVANTAGE CARTE\",\"post_address_intermarche_title\":\"Service client Intermarché\",\"post_address_intermarche\":\"CS61704\\n35517 Cesson Sévigné CEDEX\",\"associate_loyalty_card_title\":\"Associer ma carte\",\"activate_loyalty_card_title\":\"Activer ma carte\",\"loyalty_cta_create_card\":\"Créer ma carte\",\"loyalty_setup_linking_cta\":\"Activer ma carte\",\"loyalty_exceed_error_dialog_message\":\"Le montant du solde crédité sur votre carte de fidélité ne semble pas être à jour. Veuillez re saisir de nouveau le montant fidélité que vous souhaitez utiliser.\",\"loyalty_success_card_activation_page_title\":\"Ma carte de fidélité\",\"loyalty_ls_attach_success_button\":\"Continuer\",\"loyalty_ls_activation_success_button\":\"Voir ma fidélité\",\"loyalty_success_card_activation_title\":\"C’est tout bon !\",\"loyalty_success_card_attach_message\":\"Votre carte de fidélité a bien été activée.\\nL'association de votre carte de fidélité à votre compte digital peut prendre quelques minutes.\",\"loyalty_success_card_activation_message\":\"Votre carte de fidélité a bien été activée.\\nProfitez-en dès maintenant en magasin.\\nVous pouvez à tout moment associer votre carte de fidélité à votre compte pour profiter de tous ses avantages en ligne.\",\"loyalty_success_account_creation_card_attach_message\":\"<![CDATA[Votre carte de fidélité a bien été activée !<br/><br/>Terminez vite votre inscription pour profiter de tous vos avantages en ligne !<br/>Rendez-vous dans votre boîte mail <b>%s</b> pour confirmer la création de compte.<br/>L’association de votre carte de fidélité à votre compte digital peut prendre quelques minutes.<br/>Rendez-vous dans votre espace fidélité pour plus d’informations.]]>\"}"),
                                   Pair("FeatureFlipping", "{\n" +
                                           "  \"features\": [\n" +
                                           "    {\n" +
                                           "      \"id\": \"queueit\",\n" +
                                           "      \"name\": \"Queue It\",\n" +
                                           "      \"isEnabled\": false\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"lucky_cart_game\",\n" +
                                           "      \"name\": \"lucky cart game\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"too_good_to_go\",\n" +
                                           "      \"name\": \"Too good to go\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"too_good_to_go_remote\",\n" +
                                           "      \"name\": \"Too good to go avec remote\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"criteo_flagship\",\n" +
                                           "      \"name\": \"Criteo Flagship\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"datadome\",\n" +
                                           "      \"name\": \"Datadome\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"datadome_user_agent\",\n" +
                                           "      \"name\": \"Datadome user agent\",\n" +
                                           "      \"isEnabled\": false\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"didomi\",\n" +
                                           "      \"name\": \"Didomi\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"jackpot_animation\",\n" +
                                           "      \"name\": \"Animations Jackpot\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"expired_advantages_timeSlot\",\n" +
                                           "      \"name\": \"Avantages expirés\",\n" +
                                           "      \"isEnabled\": false\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"new_itm_connect\",\n" +
                                           "      \"name\": \"ITM Connect V2\",\n" +
                                           "      \"isEnabled\": false\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"chatbot\",\n" +
                                           "      \"name\": \"Chatbot\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"ls_card\",\n" +
                                           "      \"name\": \"Carte LS\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"home_edito_remote\",\n" +
                                           "      \"name\": \"Home edito remote\",\n" +
                                           "      \"isEnabled\": false\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"home_header_remote\",\n" +
                                           "      \"name\": \"Home header remote\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"marketplace\",\n" +
                                           "      \"name\": \"Marketplace\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"app_rating_popup\",\n" +
                                           "      \"name\": \"notation de l'app\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"unavailable_slots\",\n" +
                                           "      \"name\": \"Error Payment timeslot\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"notification_center\",\n" +
                                           "      \"name\": \"centre de notification\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"max_payment_reached\",\n" +
                                           "      \"name\": \"max payement atteint\",\n" +
                                           "      \"isEnabled\": false\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"zoom_product_image\",\n" +
                                           "      \"name\": \"zoom sur le produit\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"exceptional_dates\",\n" +
                                           "      \"name\": \"dates exceptionnelles\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"en_ce_moment\",\n" +
                                           "      \"name\": \"Avantage En ce moment\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"bon_plan\",\n" +
                                           "      \"name\": \"Avantage Bon Plan\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"two_benefits\",\n" +
                                           "      \"name\": \"Deux avantages\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"universes_images\",\n" +
                                           "      \"name\": \"Images des rayon\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"network_error_code_display\",\n" +
                                           "      \"name\": \"Gestion codes retour\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"help_center_v_2\",\n" +
                                           "      \"name\": \"Formulaire de contact V 2\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"lad\",\n" +
                                           "      \"name\": \"lad\",\n" +
                                           "      \"isEnabled\": false\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"display_wording_id\",\n" +
                                           "      \"name\": \"Afficher les IDs des wordings\",\n" +
                                           "      \"isEnabled\": false\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"lot_picnic\",\n" +
                                           "      \"name\": \"Lot picnic\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"nomadism\",\n" +
                                           "      \"name\": \"Nomadisme\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"message_pdv\",\n" +
                                           "      \"name\": \"Message pdv\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"score_innit\",\n" +
                                           "      \"name\": \"score Innit\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"consent_management\",\n" +
                                           "      \"name\": \"Gestion des concentements\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"feature_discovery_smart_conso\",\n" +
                                           "      \"name\": \"feature discovery smart conso\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"grammage_units\",\n" +
                                           "      \"name\": \"Unité du Grammage\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"scan_with_light_and_bell\",\n" +
                                           "      \"name\": \"Scan torche + Bip\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"60L_error_management\",\n" +
                                           "      \"name\": \"Gestion erreur 60L\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"faq\",\n" +
                                           "      \"name\": \"FAQ\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"smartconso_qestionnaire\",\n" +
                                           "      \"name\": \"Smart Conso Questionnaire\",\n" +
                                           "      \"isEnabled\": false\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"TECH_PEL_means_of_payment\",\n" +
                                           "      \"name\": \"PEL moyen de payment\",\n" +
                                           "      \"isEnabled\": false\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"app_version_status_check\",\n" +
                                           "      \"name\": \"Statut par version\",\n" +
                                           "      \"isEnabled\": false\n" +
                                           "    },\n" +
                                           "    {\n" +
                                           "      \"id\": \"usabilla_id\",\n" +
                                           "      \"name\": \"Usabilla - Feedback\",\n" +
                                           "      \"isEnabled\": true\n" +
                                           "    }\n" +
                                           "  ]\n" +
                                           "}"),
                                   Pair("edito", "{\"home\":[{\"template\":\"default\",\"title\":\"Rappel Produit\",\"message\":\"Nous invitons nos client ayant consommé des trucs ayant un numéro de série compris entre 12345678 et 23456789 a ne pas les consommer et a nous les rapporter dans les plus brefs délais.\\n\\nMerci de votre compréhension\\nIntermarché\",\"image\":\"home/warning.png\",\"cta\":\"En savoir plus\",\"link\":\"http://www.intermarche.com\",\"backgroundColor\":\"FFFFFF\",\"backgroundImage\":\"\",\"position\":{\"index\":0,\"from\":\"bottom\"}},{\"template\":\"default\",\"title\":\"Foire aux vins\",\"message\":\"Venez découvrir nos producteurs locaux ce Lundi 18 à partir de 17h dans votre Intermarché\",\"image\":\"\",\"cta\":\"En savoir plus\",\"link\":\"monintermarche://intermarche.com/boutique/PROMOTIONS\",\"backgroundColor\":\"F7F7F7\",\"textColor\":\"FFFFFF\",\"backgroundImage\":\"home/foire_vins.png\",\"position\":{\"index\":3,\"from\":\"top\"}}]}"),
                                   Pair("tooGoodToGo", "[{\"itemId\":\"07323\",\"tgtgId\":\"748s\"},{\"itemId\":\"01539\",\"tgtgId\":\"31904s\"},{\"itemId\":\"02105\",\"tgtgId\":\"706s\"},{\"itemId\":\"07556\",\"tgtgId\":\"58817s\"},{\"itemId\":\"01987\",\"tgtgId\":\"57050s\"},{\"itemId\":\"08178\",\"tgtgId\":\"56921s\"},{\"itemId\":\"50319\",\"tgtgId\":\"56467s\"},{\"itemId\":\"10516\",\"tgtgId\":\"56413s\"},{\"itemId\":\"07925\",\"tgtgId\":\"56276s\"},{\"itemId\":\"06298\",\"tgtgId\":\"56225s\"},{\"itemId\":\"07900\",\"tgtgId\":\"55442s\"},{\"itemId\":\"04178\",\"tgtgId\":\"55083s\"},{\"itemId\":\"05377\",\"tgtgId\":\"54402s\"},{\"itemId\":\"07640\",\"tgtgId\":\"54304s\"},{\"itemId\":\"08254\",\"tgtgId\":\"54293s\"},{\"itemId\":\"12160\",\"tgtgId\":\"54146s\"},{\"itemId\":\"07127\",\"tgtgId\":\"54086s\"},{\"itemId\":\"11251\",\"tgtgId\":\"54008s\"},{\"itemId\":\"09165\",\"tgtgId\":\"53413s\"},{\"itemId\":\"10494\",\"tgtgId\":\"53379s\"},{\"itemId\":\"06541\",\"tgtgId\":\"53144s\"},{\"itemId\":\"12105\",\"tgtgId\":\"52320s\"},{\"itemId\":\"09903\",\"tgtgId\":\"51933s\"},{\"itemId\":\"04150\",\"tgtgId\":\"5128s\"},{\"itemId\":\"10206\",\"tgtgId\":\"51213s\"},{\"itemId\":\"07140\",\"tgtgId\":\"51170s\"},{\"itemId\":\"07134\",\"tgtgId\":\"51117s\"},{\"itemId\":\"04253\",\"tgtgId\":\"50716s\"},{\"itemId\":\"10591\",\"tgtgId\":\"49942s\"},{\"itemId\":\"01166\",\"tgtgId\":\"49917s\"},{\"itemId\":\"07112\",\"tgtgId\":\"48777s\"},{\"itemId\":\"09133\",\"tgtgId\":\"48617s\"},{\"itemId\":\"02260\",\"tgtgId\":\"48454s\"},{\"itemId\":\"01137\",\"tgtgId\":\"48207s\"},{\"itemId\":\"04746\",\"tgtgId\":\"48004s\"},{\"itemId\":\"03392\",\"tgtgId\":\"47963s\"},{\"itemId\":\"08349\",\"tgtgId\":\"47957s\"},{\"itemId\":\"pfrai\",\"tgtgId\":\"47172s\"},{\"itemId\":\"09606\",\"tgtgId\":\"46942s\"},{\"itemId\":\"50160\",\"tgtgId\":\"46927s\"},{\"itemId\":\"01780\",\"tgtgId\":\"46580s\"},{\"itemId\":\"50333\",\"tgtgId\":\"46362s\"},{\"itemId\":\"12151\",\"tgtgId\":\"46072s\"},{\"itemId\":\"09160\",\"tgtgId\":\"46061s\"},{\"itemId\":\"01123\",\"tgtgId\":\"45814s\"},{\"itemId\":\"07470\",\"tgtgId\":\"45329s\"},{\"itemId\":\"01182\",\"tgtgId\":\"45318s\"},{\"itemId\":\"07151\",\"tgtgId\":\"45307s\"},{\"itemId\":\"01936\",\"tgtgId\":\"45294s\"},{\"itemId\":\"01158\",\"tgtgId\":\"45292s\"},{\"itemId\":\"07555\",\"tgtgId\":\"45288s\"},{\"itemId\":\"06607\",\"tgtgId\":\"44830s\"},{\"itemId\":\"08091\",\"tgtgId\":\"43203s\"},{\"itemId\":\"05100\",\"tgtgId\":\"42522s\"},{\"itemId\":\"10192\",\"tgtgId\":\"42514s\"},{\"itemId\":\"02121\",\"tgtgId\":\"42507s\"},{\"itemId\":\"07203\",\"tgtgId\":\"42468s\"},{\"itemId\":\"07152\",\"tgtgId\":\"42330s\"},{\"itemId\":\"06269\",\"tgtgId\":\"41891s\"},{\"itemId\":\"06816\",\"tgtgId\":\"41773s\"},{\"itemId\":\"01565\",\"tgtgId\":\"41213s\"},{\"itemId\":\"12156\",\"tgtgId\":\"41073s\"},{\"itemId\":\"08193\",\"tgtgId\":\"40455s\"},{\"itemId\":\"02587\",\"tgtgId\":\"39520s\"},{\"itemId\":\"01575\",\"tgtgId\":\"38929s\"},{\"itemId\":\"01248\",\"tgtgId\":\"38632s\"},{\"itemId\":\"03588\",\"tgtgId\":\"38510s\"},{\"itemId\":\"01929\",\"tgtgId\":\"38051s\"},{\"itemId\":\"50332\",\"tgtgId\":\"37529s\"},{\"itemId\":\"12169\",\"tgtgId\":\"37515s\"},{\"itemId\":\"07319\",\"tgtgId\":\"37439s\"},{\"itemId\":\"10409\",\"tgtgId\":\"37423s\"},{\"itemId\":\"10146\",\"tgtgId\":\"37411s\"},{\"itemId\":\"08486\",\"tgtgId\":\"37266s\"},{\"itemId\":\"01926\",\"tgtgId\":\"37216s\"},{\"itemId\":\"02151\",\"tgtgId\":\"37204s\"},{\"itemId\":\"10622\",\"tgtgId\":\"37181s\"},{\"itemId\":\"01138\",\"tgtgId\":\"37102s\"},{\"itemId\":\"07429\",\"tgtgId\":\"37101s\"},{\"itemId\":\"01493\",\"tgtgId\":\"37077s\"},{\"itemId\":\"01355\",\"tgtgId\":\"36905s\"},{\"itemId\":\"03308\",\"tgtgId\":\"36652s\"},{\"itemId\":\"09468\",\"tgtgId\":\"36121s\"},{\"itemId\":\"11745\",\"tgtgId\":\"36093s\"},{\"itemId\":\"04985\",\"tgtgId\":\"36014s\"},{\"itemId\":\"09322\",\"tgtgId\":\"35918s\"},{\"itemId\":\"03725\",\"tgtgId\":\"35753s\"},{\"itemId\":\"02823\",\"tgtgId\":\"35650s\"},{\"itemId\":\"02126\",\"tgtgId\":\"35646s\"},{\"itemId\":\"07027\",\"tgtgId\":\"35557s\"},{\"itemId\":\"06655\",\"tgtgId\":\"35319s\"},{\"itemId\":\"11296\",\"tgtgId\":\"35303s\"},{\"itemId\":\"08175\",\"tgtgId\":\"35238s\"},{\"itemId\":\"02823\",\"tgtgId\":\"35051s\"},{\"itemId\":\"06129\",\"tgtgId\":\"34642s\"},{\"itemId\":\"06575\",\"tgtgId\":\"34458s\"},{\"itemId\":\"50141\",\"tgtgId\":\"34400s\"},{\"itemId\":\"04864\",\"tgtgId\":\"34005s\"},{\"itemId\":\"08104\",\"tgtgId\":\"33987s\"},{\"itemId\":\"03405\",\"tgtgId\":\"33834s\"},{\"itemId\":\"06182\",\"tgtgId\":\"33491s\"},{\"itemId\":\"02320\",\"tgtgId\":\"33489s\"},{\"itemId\":\"01523\",\"tgtgId\":\"33487s\"},{\"itemId\":\"07340\",\"tgtgId\":\"33088s\"},{\"itemId\":\"08260\",\"tgtgId\":\"33047s\"},{\"itemId\":\"07480\",\"tgtgId\":\"33024s\"},{\"itemId\":\"08177\",\"tgtgId\":\"328s\"},{\"itemId\":\"04216\",\"tgtgId\":\"32733s\"},{\"itemId\":\"07133\",\"tgtgId\":\"32682s\"},{\"itemId\":\"05562\",\"tgtgId\":\"32681s\"},{\"itemId\":\"05355\",\"tgtgId\":\"32653s\"},{\"itemId\":\"01011\",\"tgtgId\":\"32550s\"},{\"itemId\":\"07122\",\"tgtgId\":\"32546s\"},{\"itemId\":\"03102\",\"tgtgId\":\"32366s\"},{\"itemId\":\"50374\",\"tgtgId\":\"32353s\"},{\"itemId\":\"07585\",\"tgtgId\":\"32223s\"},{\"itemId\":\"06679\",\"tgtgId\":\"32205s\"},{\"itemId\":\"03594\",\"tgtgId\":\"32105s\"},{\"itemId\":\"50331\",\"tgtgId\":\"32083s\"},{\"itemId\":\"02353\",\"tgtgId\":\"31910s\"},{\"itemId\":\"06146\",\"tgtgId\":\"31696s\"},{\"itemId\":\"03082\",\"tgtgId\":\"31669s\"},{\"itemId\":\"01152\",\"tgtgId\":\"31543s\"},{\"itemId\":\"06878\",\"tgtgId\":\"31471s\"},{\"itemId\":\"06583\",\"tgtgId\":\"31153s\"},{\"itemId\":\"07493\",\"tgtgId\":\"29514s\"},{\"itemId\":\"07443\",\"tgtgId\":\"29366s\"},{\"itemId\":\"06059\",\"tgtgId\":\"29104s\"},{\"itemId\":\"10123\",\"tgtgId\":\"188s\"}]"),
                                   Pair("faq", "{\n" +
                                           "  \"FAQ\": [\n" +
                                           "    {\n" +
                                           "      \"key\": \"innit\",\n" +
                                           "      \"label\": \"Mon score avec Innit\",\n" +
                                           "      \"picto\": \"innit-logo-green.png\",\n" +
                                           "      \"entries\": [\n" +
                                           "        {\n" +
                                           "          \"type\": \"question\",\n" +
                                           "          \"label\": \"Qu'est-ce que c'est le score Innit ?\",\n" +
                                           "          \"values\": [\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"Le score Innit est une évaluation, indépendante, de la qualité des produits alimentaires. Intermarché, associé à la start-up Innit, propose ce nouveau service pour vous aider à mieux choisir les produits qui vous conviennent.\"\n" +
                                           "            }\n" +
                                           "          ]\n" +
                                           "        },\n" +
                                           "        {\n" +
                                           "          \"type\": \"question\",\n" +
                                           "          \"label\": \"Comment marche ce score ?\",\n" +
                                           "          \"values\": [\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"Le score Innit vous propose une note sur une majorité de produits alimentaires pour vous aider à mieux choisir. Calculée sur 100, la note prend en compte les valeurs nutritionnelles du produit (sur 60 points), la présence d'additifs (30 points) et la certification bio (10 points). Vous l'aurez compris, plus la note est haute, meilleur est le produit sur l'ensemble des critères considérés.\"\n" +
                                           "            }\n" +
                                           "          ]\n" +
                                           "        },\n" +
                                           "        {\n" +
                                           "          \"type\": \"question\",\n" +
                                           "          \"label\": \"Comment se repérer ?\",\n" +
                                           "          \"values\": [\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"Grâce aux codes couleur du score Innit, vous pouvez, en un clin d’œil, identifier les produits les mieux notés.\"\n" +
                                           "            },\n" +
                                           "            {\n" +
                                           "              \"type\": \"image\",\n" +
                                           "              \"value\": \"echelleScoreInnit.png\",\n" +
                                           "              \"accessibility\": \"Echelle des scores Innit : de 80 à 100 c'est très bon, de 60 à 80 c'est bon, de 40 à 60 c'est okay, de 20 à 40 c'est médiocre, de 0 à 20 c'est mauvais.\",\n" +
                                           "              \"height\": 227\n" +
                                           "            }\n" +
                                           "          ]\n" +
                                           "        },\n" +
                                           "        {\n" +
                                           "          \"type\": \"question\",\n" +
                                           "          \"label\": \"Qui est Innit ?\",\n" +
                                           "          \"values\": [\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"Innit est une start-up réunissant des experts en technologie digitale appliquée à l’alimentation. Son ambition ? Simplifier la recherche, la comparaison et la lecture des informations que vous pouvez trouver sur les produits alimentaires, pour vous aider à mieux choisir et à mieux consommer.\\n\\nEn s’appuyant sur des recommandations scientifiques et un comité composé d’experts indépendants, Innit a développé un score qui permet d'évaluer les produits sur trois axes : la composition nutritionnelle, la présence et la nature des additifs, la certification bio.\"\n" +
                                           "            },\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"En savoir plus sur notre partenaire Innit.\",\n" +
                                           "              \"action\": {\n" +
                                           "                \"type\": \"redirection\",\n" +
                                           "                \"value\": \"https://www.innit.fr/\"\n" +
                                           "              }\n" +
                                           "            }\n" +
                                           "          ]\n" +
                                           "        },\n" +
                                           "        {\n" +
                                           "          \"type\": \"question\",\n" +
                                           "          \"label\": \"Pourquoi le critère bio est-il inclus dans l'évaluation du score Innit ?\",\n" +
                                           "          \"values\": [\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"Pour compléter le score Innit, les produits certifiés BIO (labels français et/ou européens) sont valorisés à hauteur de 10% de la note globale.\\n\\nLe Comité scientifique d'Innit intègre la dimension BIO dans le calcul du score standard Innit pour encourager une alimentation plus vertueuse pour la santé et l'environnement conformément aux recommandations de santé publique.\\n\\nEn effet, d'après un récent avis du Haut conseil de santé publique, le Bio est un mode de production permettant de limiter l’exposition aux pesticides.* Les nouvelles recommandations du PNNS (Programme National Nutrition Santé),  encouragent également à privilégier les fruits, légumes, légumes secs ou féculents complets bio quand cela est possible.** Enfin, des études récentes ont montré que certains produits bio présentent de réels atouts nutritionnels (par exemple un lait bio plus riche en oméga 3).***\\n\\nNéanmoins, le Comité scientifique d'Innit considère que le Bio est, et doit demeurer, un choix individuel à la fois alimentaire, environnemental et sociétal.\"\n" +
                                           "            },\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"* Haut conseil de santé publique (avis de février 2017)\"\n" +
                                           "            },\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"** https://www.mangerbouger.fr/Les-recommandations/\",\n" +
                                           "              \"action\": {\n" +
                                           "                \"type\": \"redirection\",\n" +
                                           "                \"value\": \"https://www.mangerbouger.fr/Les-recommandations/\"\n" +
                                           "              }\n" +
                                           "            },\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"*** https://research.ncl.ac.uk/nefg/QOF/crops/page.php?LAN=FR\",\n" +
                                           "              \"action\": {\n" +
                                           "                \"type\": \"redirection\",\n" +
                                           "                \"value\": \"https://research.ncl.ac.uk/nefg/QOF/crops/page.php?LAN=FR\"\n" +
                                           "              }\n" +
                                           "            },\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"https://www.ncbi.nlm.nih.gov/pubmed/26878105\",\n" +
                                           "              \"action\": {\n" +
                                           "                \"type\": \"redirection\",\n" +
                                           "                \"value\": \"https://www.ncbi.nlm.nih.gov/pubmed/26878105\"\n" +
                                           "              }\n" +
                                           "            }\n" +
                                           "          ]\n" +
                                           "        },\n" +
                                           "        {\n" +
                                           "          \"type\": \"question\",\n" +
                                           "          \"label\": \"Je souhaite contacter Innit\",\n" +
                                           "          \"values\": [\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"Vous pouvez contacter Innit par mail, à l'adresse suivante :\"\n" +
                                           "            },\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \" questions@innit.com\",\n" +
                                           "              \"action\": {\n" +
                                           "                \"type\": \"email\",\n" +
                                           "                \"value\": \"questions@innit.com\"\n" +
                                           "              }\n" +
                                           "            }\n" +
                                           "          ]\n" +
                                           "        },\n" +
                                           "        {\n" +
                                           "          \"type\": \"question\",\n" +
                                           "          \"label\": \"Pourquoi certains produits n’ont  pas de score Innit ?\",\n" +
                                           "          \"values\": [\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"Le score Innit s’applique aux produits alimentaires. Mais certains peuvent ne pas avoir de score :\\n- Les produits sans code-barres fixe, comme par exemple les fruits et légumes en vrac ou les produits à la coupe\\n- Les produits de nutrition infantile, qui répondent à des objectifs nutritionnels bien spécifiques\\n- Les aliments pour animaux\\n- Les alcools\\n- Les substituts et compléments alimentaires\\n- Les produits conditionnés bruts tels que le sel, le sucre, le thé, le café, le cacao pur, les herbes, les levures, le miel, les épices, les vinaigres, etc.\\n- Tout autre produit pour lequel il manquerait des informations indispensables au calcul du score Innit\"\n" +
                                           "            }\n" +
                                           "          ]\n" +
                                           "        },\n" +
                                           "        {\n" +
                                           "          \"type\": \"question\",\n" +
                                           "          \"label\": \"Comment est évaluée la partie « Nutrition » du score standard Innit ?\",\n" +
                                           "          \"values\": [\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"Le profil nutritionnel du produit est réalisé sur la base du Nutri-Score, dont le mode de calcul a été validé par les autorités de santé publique françaises.\\nLe Nutri-Score est calculé en attribuant :\\n> Des points en plus pour les éléments à favoriser : fibres, protéines, fruits et légumes.\\n> Des points en moins pour les éléments à limiter : énergie (calories), acides gras saturés, sucres, sel.\\n\\nConçu dans le cadre du Programme National Nutrition Santé, le Nutri-Score a été adopté par un grand nombre d’acteurs français de l’agroalimentaire (industriels, distributeurs…). Ce qui en fait une base de comparaison nutritionnelle objective, et un indicateur particulièrement pertinent pour évaluer le profil nutritionnel des produits. C’est pourquoi Innit a choisi de donner au Nutri-Score le poids le plus important dans son score standard (60% du score).\"\n" +
                                           "            }\n" +
                                           "          ]\n" +
                                           "        },\n" +
                                           "        {\n" +
                                           "          \"type\": \"question\",\n" +
                                           "          \"label\": \"Comment est évaluée la partie « Additifs » du score standard Innit ?\",\n" +
                                           "          \"values\": [\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"30% du score standard Innit prend en compte le nombre et la nature des additifs présents dans le produit :\\n- plus un produit possède d’additifs, plus son score sera dégradé.\\n- l’impact potentiel de l’additif sur la santé est pris en compte dans le score après analyse et classement dans une de ces quatre catégories : Acceptable (couleur vert), Tolérable (couleur jaune), Vigilance pour certaines populations / Peu recommandable (couleur orange), A éviter (couleur rouge).\\n\\n- Chaque additif classé comme «Tolérable » occasionnera des points en moins sur le score standard Innit. Des points supplémentaires seront enlevés pour les classes d’additifs « Peu recommandables » et « A éviter ».\\n\\nGrâce au détail du score standard Innit vous pouvez consulter la liste des additifs présents dans le produit et leur classement.\\nPour établir cette classification, Innit suit les recommandations de son Comité scientifique qui s'appuie sur les recommandations des autorités de sécurité sanitaire françaises et européennes* **, du Centre international de recherche sur le cancer et des associations de consommateurs.\\n\\nAujourd’hui, si un certain nombre d’additifs sont reconnus par tous comme « Acceptables », la communauté scientifique reste divisée sur les impacts à long terme de plusieurs additifs et de leurs effets « combinés ». De plus, certains additifs actuellement autorisés sont en cours de réévaluation par les autorités compétentes concernant leurs impacts sur la santé. D’ailleurs, le PNNS (Programme National Nutrition Santé) français recommande de privilégier les aliments sans additifs ou avec peu d'additifs par principe de précaution.\\n\\nC’est pourquoi, suivant les avis de son Comité scientifique, le score standard Innit tient compte à la fois des additifs autorisés mais aussi des demandes de réévaluations et des études en cours.\\n\\n*European Food Safety Authority (Autorité européenne de sécurité des aliments)\\n**Agence française de sécurité sanitaire de l’alimentation, de l’environnement et du travail\"\n" +
                                           "            }\n" +
                                           "          ]\n" +
                                           "        },\n" +
                                           "        {\n" +
                                           "          \"type\": \"question\",\n" +
                                           "          \"label\": \"D'où viennent les données utilisées par Innit pour calculer le score d'un produit ?\",\n" +
                                           "          \"values\": [\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"Innit utilise les données qui sont mises à disposition par le site ou l'application proposant le produit.\\n\\nCes données sont, pour la grande majorité, des informations publiques d'étiquetage produit obligatoires, fournies par le fabriquant du produit et transmises au site ou à l'application.\"\n" +
                                           "            }\n" +
                                           "          ]\n" +
                                           "        },\n" +
                                           "        {\n" +
                                           "          \"type\": \"question\",\n" +
                                           "          \"label\": \"J'ai repéré une erreur sur le score d'un produit\",\n" +
                                           "          \"values\": [\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"Malgré les multiples contrôles et les systèmes de vérification fréquents mis en place par Innit, il est possible qu’une erreur non repérée puisse fausser le score.\\n\\nSi vous détectez une erreur sur le score d'un produit, vous pouvez contacter Innit par mail à l'adresse suivante : questions@innit.com. Innit s’engage à vérifier et à corriger ces potentielles erreurs dans les plus brefs délais.\\n\\nSi l'erreur détectée concerne une donnée d'un produit, les équipes Innit remontent l'information au site ou à l'application afin que la correction puisse être effectuée en collaboration avec le fabricant.\"\n" +
                                           "            },\n" +
                                           "            {\n" +
                                           "              \"type\": \"text\",\n" +
                                           "              \"value\": \"Contacter Innit\",\n" +
                                           "              \"action\": {\n" +
                                           "                \"type\": \"email\",\n" +
                                           "                \"value\": \"questions@innit.com\"\n" +
                                           "              }\n" +
                                           "            }\n" +
                                           "          ]\n" +
                                           "        }\n" +
                                           "      ]\n" +
                                           "    }\n" +
                                           "  ]\n" +
                                           "}"),
                                    Pair("scoreInnitLevels", "{\n" +
                                            "  \"levels\": [\n" +
                                            "    {\n" +
                                            "      \"key\": \"badMatch\",\n" +
                                            "      \"color\": \"#CF0000\",\n" +
                                            "      \"min\": 0,\n" +
                                            "      \"max\": 19,\n" +
                                            "      \"labelHeader\": \"Très faible\",\n" +
                                            "      \"labelDescription\": \"Très faible\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"weakMatch\",\n" +
                                            "      \"color\": \"#F45E21\",\n" +
                                            "      \"min\": 20,\n" +
                                            "      \"max\": 39,\n" +
                                            "      \"labelHeader\": \"Faible\",\n" +
                                            "      \"labelDescription\": \"Faible\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"okayMatch\",\n" +
                                            "      \"color\": \"#FFBD24\",\n" +
                                            "      \"min\": 40,\n" +
                                            "      \"max\": 59,\n" +
                                            "      \"labelHeader\": \"Correct\",\n" +
                                            "      \"labelDescription\": \"Correct\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"goodMatch\",\n" +
                                            "      \"color\": \"#26A509\",\n" +
                                            "      \"min\": 60,\n" +
                                            "      \"max\": 79,\n" +
                                            "      \"labelHeader\": \"Bon\",\n" +
                                            "      \"labelDescription\": \"Bon\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"excellentMatch\",\n" +
                                            "      \"color\": \"#1F6C0D\",\n" +
                                            "      \"min\": 80,\n" +
                                            "      \"max\": 100,\n" +
                                            "      \"labelHeader\": \"Très bon\",\n" +
                                            "      \"labelDescription\": \"Très bon\"\n" +
                                            "    }\n" +
                                            "  ],\n" +
                                            "  \"additiveLevels\": [\n" +
                                            "    {\n" +
                                            "      \"key\": \"high\",\n" +
                                            "      \"color\": \"#CF0000\",\n" +
                                            "      \"labelHeader\": \"À éviter\",\n" +
                                            "      \"labelDescription\": \"\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"high\",\n" +
                                            "      \"color\": \"#CF0000\",\n" +
                                            "      \"labelHeader\": \"À éviter\",\n" +
                                            "      \"labelDescription\": \"\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"moderate\",\n" +
                                            "      \"color\": \"#F45E21\",\n" +
                                            "      \"labelHeader\": \"Peu recommandable\",\n" +
                                            "      \"labelHeaderPlural\": \"Peu recommandables\",\n" +
                                            "      \"labelDescription\": \"\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"low\",\n" +
                                            "      \"color\": \"#FFBD24\",\n" +
                                            "      \"labelHeader\": \"Tolérable\",\n" +
                                            "      \"labelHeaderPlural\": \"Tolérables\",\n" +
                                            "      \"labelDescription\": \"Vigilance pour certaines populations\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"safe\",\n" +
                                            "      \"color\": \"#26A509\",\n" +
                                            "      \"labelHeader\": \"Acceptable\",\n" +
                                            "      \"labelHeaderPlural\": \"Acceptables\",\n" +
                                            "      \"labelDescription\": \"\"\n" +
                                            "    }\n" +
                                            "  ],\n" +
                                            "  \"chips\": [\n" +
                                            "    {\n" +
                                            "      \"key\": \"bad\",\n" +
                                            "      \"color\": \"#CF0000\",\n" +
                                            "      \"labelHeader\": \"Mauvais\",\n" +
                                            "      \"labelDescription\": \"La teneur dépasse les préconisations communément admises\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"weak\",\n" +
                                            "      \"color\": \"#F45E21\",\n" +
                                            "      \"labelHeader\": \"Médiocre\",\n" +
                                            "      \"labelDescription\": \"La teneur en ce nutriment se rapproche des limites recommandées et demande une attention particulière en fonction des portions et de la fréquence de consommation.\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"ok\",\n" +
                                            "      \"color\": \"#FFBD24\",\n" +
                                            "      \"labelHeader\": \"Moyen\",\n" +
                                            "      \"labelDescription\": \"La teneur en ce nutriment se situe dans une tranche moyenne entre les seuils maximaux et minimaux recommandés. Veillez toutefois à adapter la consommation de ce produit en fonction de vos autres apports journaliers.\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"insignificant\",\n" +
                                            "      \"color\": \"#9B9B9B\",\n" +
                                            "      \"labelHeader\": \"Présence (non-significative)\",\n" +
                                            "      \"labelDescription\": \"Ce nutriment est intéressant, mais sa teneur est inférieure aux valeurs permettant d’identifier le produit comme une bonne ou excellente source pour ce nutriment.\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"good\",\n" +
                                            "      \"color\": \"#26A509\",\n" +
                                            "      \"labelHeader\": \"Bon\",\n" +
                                            "      \"labelDescription\": \"La teneur en ce nutriment est bonne\"\n" +
                                            "    },\n" +
                                            "    {\n" +
                                            "      \"key\": \"excellent\",\n" +
                                            "      \"color\": \"#1F6C0D\",\n" +
                                            "      \"labelHeader\": \"Excellent\",\n" +
                                            "      \"labelDescription\": \"La teneur en ce nutriment est excellente\"\n" +
                                            "    }\n" +
                                            "  ]\n" +
                                            "}"))

const val FEATURE_FLIPPING_REMOTE_KEY = "FeatureFlipping"
const val INNIT_SCORE_LEVELS_REMOTE_KEY = "scoreInnitLevels"
const val INNIT_LABELS_REMOTE_KEY="InnitLabels"
const val QUESTIONNAIRE_REMOTE_KEY="questionnaireSES"
const val FAQ_REMOTE_KEY = "faq"
