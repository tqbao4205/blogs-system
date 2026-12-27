import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { SiteSettingsProvider } from './context/SiteSettingsContext';
import { LoginPage } from './pages/LoginPage';
import { RegisterPage } from './pages/RegisterPage';
import { VerifyEmailPage } from './pages/VerifyEmailPage';
import { ForgotPasswordPage } from './pages/ForgotPasswordPage';
import { ResetPasswordPage } from './pages/ResetPasswordPage';
import { AccountPage } from './pages/AccountPage';
import { AuthorPage } from './pages/AuthorPage';
import { AdminMembersPage } from './pages/AdminMembersPage';
import { AdminAuditLogsPage } from './pages/AdminAuditLogsPage';
import { AdminTagsPage } from './pages/AdminTagsPage';
import { AdminPostsPage } from './pages/AdminPostsPage';
import { AdminPostEditorPage } from './pages/AdminPostEditorPage';
import { HomePage } from './pages/HomePage';
import { PostDetailPage } from './pages/PostDetailPage';
import { StaticPageView } from './pages/StaticPageView';
import { TagArchivePage } from './pages/TagArchivePage';
import { AdminPagesPage } from './pages/AdminPagesPage';
import { AdminMediaPage } from './pages/AdminMediaPage';
import { BookmarksPage } from './pages/BookmarksPage';
import { AdminCommentsPage } from './pages/AdminCommentsPage';
import { AdminAnalyticsPage } from './pages/AdminAnalyticsPage';
import { AdminNewsletterPage } from './pages/AdminNewsletterPage';
import { AdminSettingsPage } from './pages/AdminSettingsPage';
import { NewsletterConfirmPage } from './pages/NewsletterConfirmPage';
import { NewsletterUnsubscribePage } from './pages/NewsletterUnsubscribePage';

export default function App() {
  return (
    <AuthProvider>
      <SiteSettingsProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/" element={<HomePage />} />
            <Route path="/posts/:slug" element={<PostDetailPage />} />
            <Route path="/tags/:slug" element={<TagArchivePage />} />
            <Route path="/pages/:slug" element={<StaticPageView />} />
            <Route path="/auth/login" element={<LoginPage />} />
            <Route path="/admin/login" element={<LoginPage isAdmin />} />
            <Route path="/auth/register" element={<RegisterPage />} />
            <Route path="/auth/verify-email" element={<VerifyEmailPage />} />
            <Route path="/newsletter/confirm" element={<NewsletterConfirmPage />} />
            <Route path="/newsletter/unsubscribe" element={<NewsletterUnsubscribePage />} />
            <Route path="/auth/forgot-password" element={<ForgotPasswordPage />} />
            <Route path="/auth/reset-password" element={<ResetPasswordPage />} />
            <Route path="/account" element={<AccountPage />} />
            <Route path="/bookmarks" element={<BookmarksPage />} />
            <Route path="/authors/:slug" element={<AuthorPage />} />
            <Route path="/admin" element={<Navigate to="/admin/analytics" replace />} />
            <Route path="/admin/analytics" element={<AdminAnalyticsPage />} />
            <Route path="/admin/posts" element={<AdminPostsPage />} />
            <Route path="/admin/posts/new" element={<AdminPostEditorPage />} />
            <Route path="/admin/posts/:id" element={<AdminPostEditorPage />} />
            <Route path="/admin/pages" element={<AdminPagesPage />} />
            <Route path="/admin/media" element={<AdminMediaPage />} />
            <Route path="/admin/tags" element={<AdminTagsPage />} />
            <Route path="/admin/comments" element={<AdminCommentsPage />} />
            <Route path="/admin/newsletter" element={<AdminNewsletterPage />} />
            <Route path="/admin/members" element={<AdminMembersPage />} />
            <Route path="/admin/audit-logs" element={<AdminAuditLogsPage />} />
            <Route path="/admin/settings" element={<AdminSettingsPage />} />
            <Route path="*" element={<Navigate to="/auth/login" replace />} />
          </Routes>
        </BrowserRouter>
      </SiteSettingsProvider>
    </AuthProvider>
  );
}
