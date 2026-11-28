import React from 'react';
import { useAuth } from '../context/AuthContext';
import { User as UserIcon, Shield, Mail, Calendar } from 'lucide-react';

export const Profile: React.FC = () => {
  const { user } = useAuth();

  return (
    <div style={{ maxWidth: '600px', margin: '0 auto' }}>
      <div className="card">
        <div style={{ display: 'flex', alignItems: 'center', gap: '20px', marginBottom: '28px' }}>
          <div
            style={{
              width: '64px',
              height: '64px',
              borderRadius: '50%',
              backgroundColor: 'var(--primary-light)',
              color: 'var(--primary)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              fontSize: '28px',
              fontWeight: 700,
            }}
          >
            {user?.fullName ? user.fullName.charAt(0).toUpperCase() : 'U'}
          </div>

          <div>
            <h2 style={{ fontSize: '20px', fontWeight: 700 }}>{user?.fullName || user?.username}</h2>
            <div style={{ display: 'flex', alignItems: 'center', gap: '6px', color: 'var(--text-secondary)', fontSize: '13px', marginTop: '2px' }}>
              <Shield size={14} color="var(--primary)" />
              <span>{user?.role} Role</span>
            </div>
          </div>
        </div>

        <div style={{ borderTop: '1px solid var(--border-color)', paddingTop: '20px', display: 'flex', flexDirection: 'column', gap: '16px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
            <UserIcon size={18} color="var(--text-muted)" />
            <div>
              <div style={{ fontSize: '12px', color: 'var(--text-secondary)' }}>Username</div>
              <div style={{ fontWeight: 600, fontSize: '14px' }}>{user?.username}</div>
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
            <Mail size={18} color="var(--text-muted)" />
            <div>
              <div style={{ fontSize: '12px', color: 'var(--text-secondary)' }}>Email Address</div>
              <div style={{ fontWeight: 600, fontSize: '14px' }}>{user?.email}</div>
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
            <Calendar size={18} color="var(--text-muted)" />
            <div>
              <div style={{ fontSize: '12px', color: 'var(--text-secondary)' }}>User Account ID</div>
              <div style={{ fontWeight: 600, fontSize: '14px' }}>USER #{user?.id}</div>
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
            <Shield size={18} color="var(--text-muted)" />
            <div>
              <div style={{ fontSize: '12px', color: 'var(--text-secondary)' }}>Authentication</div>
              <div style={{ fontWeight: 600, fontSize: '14px' }}>Protected session active</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Profile;
