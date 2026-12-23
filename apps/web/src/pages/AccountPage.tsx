import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import { Camera } from 'lucide-react';
import { api, ApiResponse } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import { Badge, Button, Card, Input, PasswordInput, Toast } from '../components/ui';

interface Profile {
  userId: string;
  email: string;
  displayName: string;
  role: string;
  emailVerified: boolean;
  bio: string | null;
  avatarUrl: string | null;
}

export function AccountPage() {
  const navigate = useNavigate();
  const { logout } = useAuth();
  const [profile, setProfile] = useState<Profile | null>(null);
  const [displayName, setDisplayName] = useState('');
  const [bio, setBio] = useState('');
  const [avatar, setAvatar] = useState<File | null>(null);
  const [avatarPreview, setAvatarPreview] = useState<string | null>(null);
  const [newPassword, setNewPassword] = useState('');
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    api.get<ApiResponse<Profile>>('/profile/me')
      .then((res) => {
        setProfile(res.data.data);
        setDisplayName(res.data.data.displayName);
        setBio(res.data.data.bio || '');
      })
      .catch(() => navigate('/auth/login'));
  }, [navigate]);

  useEffect(() => {
    if (!avatar) {
      setAvatarPreview(null);
      return;
    }
    const objectUrl = URL.createObjectURL(avatar);
    setAvatarPreview(objectUrl);
    return () => URL.revokeObjectURL(objectUrl);
  }, [avatar]);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setNotice('');
    setError('');
    setSaving(true);
    try {
      const form = new FormData();
      form.append('displayName', displayName);
      form.append('bio', bio);
      if (avatar) form.append('avatar', avatar);
      const res = await api.put<ApiResponse<Profile>>('/profile/me', form, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });
      setProfile(res.data.data);
      setAvatar(null);
      setNotice('Profile updated successfully.');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to update profile');
    } finally {
      setSaving(false);
    }
  };

  const handleResendVerify = async () => {
    setNotice('');
    setError('');
    try {
      await api.post('/auth/resend-verification');
      setNotice('Verification email queued. Check Mailpit.');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Could not resend verification email');
    }
  };

  const handleChangePassword = async (e: React.FormEvent) => {
    e.preventDefault();
    setNotice('');
    setError('');
    try {
      await api.post('/auth/change-password', { newPassword });
      setNewPassword('');
      setNotice('Password changed successfully.');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to change password');
    }
  };

  const handleLogout = async (allDevices: boolean) => {
    await logout(allDevices);
    navigate('/auth/login');
  };

  if (!profile) return null;

  const shownAvatar =
    avatarPreview ||
    profile.avatarUrl ||
    `https://ui-avatars.com/api/?name=${encodeURIComponent(profile.displayName)}&background=15171a&color=fff&size=160`;

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      <header className="sticky top-0 z-20 border-b border-[#E5EFF5] bg-white/95 backdrop-blur-sm">
        <div className="mx-auto flex h-16 max-w-3xl items-center justify-between px-6">
          <Link
            to="/"
            className="inline-flex items-center gap-1.5 text-sm font-medium text-[#54666D] transition hover:text-[#15171A]"
          >
            <ArrowLeft className="h-4 w-4" />
            Back to home
          </Link>
          <Link to="/" className="text-base font-bold tracking-tight text-[#15171A]">
            Blogs System
          </Link>
        </div>
      </header>

      <div className="mx-auto max-w-2xl space-y-6 px-4 py-10">
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold tracking-tight text-[#15171A]">Account settings</h1>
            <p className="text-sm text-ghost-muted">{profile.email}</p>
          </div>
          <Badge tone={profile.emailVerified ? 'success' : 'danger'}>
            {profile.emailVerified ? 'Verified' : 'Unverified'}
          </Badge>
        </div>

      {!profile.emailVerified && (
        <Card className="flex items-center justify-between border-amber-200 bg-amber-50">
          <p className="text-sm text-amber-900">Please verify your email to unlock commenting.</p>
          <Button variant="secondary" onClick={handleResendVerify}>Resend email</Button>
        </Card>
      )}

      {notice && <Toast message={notice} tone="success" onClose={() => setNotice('')} />}
      {error && <Toast message={error} tone="danger" onClose={() => setError('')} />}

      <Card className="space-y-6">
        <form onSubmit={handleSaveProfile} className="space-y-5">
          <div className="flex items-center gap-5">
            <div className="relative">
              <img
                src={shownAvatar}
                alt="Avatar preview"
                className="h-20 w-20 rounded-full border border-ghost-border object-cover shadow-sm"
              />
              {avatarPreview && (
                <span className="absolute -bottom-1 left-1/2 -translate-x-1/2 rounded-full bg-ghost-ink px-2 py-0.5 text-[10px] font-medium text-white">
                  Preview
                </span>
              )}
            </div>
            <div className="space-y-1.5">
              <label className="inline-flex cursor-pointer items-center gap-2 rounded-md border border-ghost-border bg-white px-3 py-1.5 text-sm font-medium text-ghost-ink transition hover:bg-ghost-surface">
                <Camera className="h-4 w-4" />
                Change photo
                <input
                  type="file"
                  accept="image/jpeg,image/png,image/webp,image/avif"
                  onChange={(e) => setAvatar(e.target.files?.[0] || null)}
                  className="hidden"
                />
              </label>
              <p className="text-xs text-ghost-muted">JPEG, PNG, WebP or AVIF. Max 2MB.</p>
            </div>
          </div>

          <Input label="Display name" value={displayName} onChange={(e) => setDisplayName(e.target.value)} minLength={2} maxLength={60} required />

          <label className="block space-y-1.5">
            <div className="flex items-center justify-between">
              <span className="text-sm font-medium text-ghost-ink">Bio</span>
              <span className="text-xs text-ghost-muted">{bio.length}/300</span>
            </div>
            <textarea
              value={bio}
              onChange={(e) => setBio(e.target.value)}
              maxLength={300}
              rows={3}
              placeholder="Write a short bio about yourself..."
              className="w-full rounded-md border border-ghost-border bg-white px-3 py-2 text-sm text-ghost-ink placeholder-ghost-muted focus:border-ghost-ink focus:outline-none"
            />
          </label>

          <div className="flex justify-end">
            <Button type="submit" disabled={saving}>{saving ? 'Saving...' : 'Save profile'}</Button>
          </div>
        </form>
      </Card>

      <Card>
        <form onSubmit={handleChangePassword} className="space-y-4">
          <h2 className="text-base font-semibold">Change password</h2>
          <PasswordInput label="New password" value={newPassword} onChange={(e) => setNewPassword(e.target.value)} minLength={8} required />
          <div className="flex justify-end">
            <Button type="submit" variant="secondary">Update password</Button>
          </div>
        </form>
      </Card>

      <Card className="flex items-center justify-between">
        <div>
          <h2 className="text-base font-semibold">Sessions</h2>
          <p className="text-xs text-ghost-muted">Sign out from this device or all active devices.</p>
        </div>
        <div className="flex gap-2">
          <Button variant="secondary" onClick={() => handleLogout(false)}>Sign out</Button>
          <Button variant="danger" onClick={() => handleLogout(true)}>Sign out all</Button>
        </div>
      </Card>
      </div>
    </div>
  );
}
