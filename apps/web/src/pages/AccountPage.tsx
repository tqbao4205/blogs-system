import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api, ApiResponse } from '../lib/api';
import { useAuth } from '../context/AuthContext';
import { Badge, Button, Card, Input, PasswordInput } from '../components/ui';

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
  const [newPassword, setNewPassword] = useState('');
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    api.get<ApiResponse<Profile>>('/profile/me')
      .then((res) => {
        setProfile(res.data.data);
        setDisplayName(res.data.data.displayName);
        setBio(res.data.data.bio || '');
      })
      .catch(() => navigate('/auth/login'));
  }, [navigate]);

  const handleSaveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setNotice('');
    setError('');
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

  return (
    <div className="mx-auto max-w-2xl space-y-6 px-4 py-10">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Account</h1>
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

      {notice && <p className="text-sm text-emerald-700">{notice}</p>}
      {error && <p className="text-sm text-ghost-danger">{error}</p>}

      <Card>
        <form onSubmit={handleSaveProfile} className="space-y-4">
          <div className="flex items-center gap-4">
            <img
              src={profile.avatarUrl || `https://ui-avatars.com/api/?name=${encodeURIComponent(profile.displayName)}`}
              alt="Avatar"
              className="h-16 w-16 rounded-full border border-ghost-border object-cover"
            />
            <input type="file" accept="image/jpeg,image/png,image/webp,image/avif" onChange={(e) => setAvatar(e.target.files?.[0] || null)} className="text-xs text-ghost-muted" />
          </div>
          <Input label="Display name" value={displayName} onChange={(e) => setDisplayName(e.target.value)} minLength={2} maxLength={60} required />
          <label className="block space-y-1.5">
            <span className="text-sm font-medium text-ghost-ink">Bio</span>
            <textarea
              value={bio}
              onChange={(e) => setBio(e.target.value)}
              maxLength={300}
              rows={3}
              className="w-full rounded-md border border-ghost-border bg-white px-3 py-2 text-sm focus:border-ghost-ink focus:outline-none"
            />
          </label>
          <Button type="submit">Save profile</Button>
        </form>
      </Card>

      <Card>
        <form onSubmit={handleChangePassword} className="space-y-4">
          <h2 className="text-base font-semibold">Change password</h2>
          <PasswordInput label="New password" value={newPassword} onChange={(e) => setNewPassword(e.target.value)} minLength={8} required />
          <Button type="submit" variant="secondary">Update password</Button>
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
  );
}
