package com.saltech.urdocs.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Resume : Screen("resume")
    object ResumeTraditional : Screen("resume_traditional")
    object ResumeChronological : Screen("resume_chronological")
    object ResumeChronologicalPicker : Screen("resume_chronological_picker")
    object ResumeChronological2 : Screen("resume_chronological_2")
    object ResumeChronological3 : Screen("resume_chronological_3")
    object ResumeMoreTemplates : Screen("resume_more_templates")
    object ResumeTemplateGallery : Screen("resume_template_gallery")
    object AiTemplate : Screen("ai_template/{htmlFile}") {
      fun createRoute(htmlFile: String) = "ai_template/$htmlFile"
    }
    object HtmlTemplateGallery : Screen("html_template_gallery")
    object ResumeTemplateForm : Screen("resume_template_form/{templateName}") {
      fun createRoute(templateName: String) = "resume_template_form/$templateName"
    }
    object BioData : Screen("biodata")
    object BioDataStandard : Screen("biodata_standard")
    object BioDataPhForm : Screen("biodata_ph_form")
    object BioDataBlack : Screen("biodata_black")
    object BioDataBlue : Screen("biodata_blue")
    object BioDataMoreTemplates : Screen("biodata_more_templates")
    object BioDataTemplateForm : Screen("biodata_template_form/{templateName}") {
      fun createRoute(templateName: String) = "biodata_template_form/$templateName"
    }
    object Letters : Screen("letters")
    object Interview : Screen("interview")
    object PostJob : Screen("postjob")
    object InterviewSession : Screen("interview_session/{mode}") {
      fun createRoute(mode: String) = "interview_session/$mode"
    }
    object JobResearcher : Screen("job_researcher")
    object Settings : Screen("settings")
    object MyProfile : Screen("my_profile")
    object MyInfo : Screen("my_info")
    object Login : Screen("login")
    object PrivacyPolicy : Screen("privacy_policy")
    object CommunityGuidelines : Screen("community_guidelines")
    object TermsConditions : Screen("terms_conditions")
    object DataPermissions : Screen("data_permissions")
    object AboutDeveloper : Screen("about_developer")
    object SelfieCapture : Screen("selfie_capture/{returnTo}") {
      fun createRoute(returnTo: String) = "selfie_capture/$returnTo"
    }
    object LetterAssistant : Screen("letter_assistant/{letterType}") {
      fun createRoute(letterType: String) = "letter_assistant/$letterType"
    }
}
