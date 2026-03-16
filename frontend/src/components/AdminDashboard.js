import React, { useState, useEffect } from 'react';
import styled from 'styled-components';
import axios from 'axios';
import { Line, Bar, Doughnut } from 'react-chartjs-2';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement,
} from 'chart.js';

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement
);

const DashboardContainer = styled.div`
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem;
  position: relative;
  z-index: 1;
`;

const DashboardTitle = styled.h1`
  color: #2d5016;
  text-align: center;
  margin-bottom: 2rem;
  font-size: 2rem;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
`;

const MetricsGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
`;

const MetricCard = styled.div`
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 20px;
  padding: 1.5rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  text-align: center;
  border: 2px solid rgba(139, 195, 74, 0.3);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: -50%;
    right: -50%;
    width: 200%;
    height: 200%;
    background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
    pointer-events: none;
  }
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
    border-color: rgba(139, 195, 74, 0.5);
  }
`;

const MetricValue = styled.div`
  font-size: 2.2rem;
  font-weight: bold;
  color: #2d5016;
  margin-bottom: 0.5rem;
  position: relative;
  z-index: 1;
`;

const MetricLabel = styled.div`
  color: #4a6741;
  font-size: 0.95rem;
  font-weight: 500;
  position: relative;
  z-index: 1;
`;

const ChartsGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 2rem;
  margin-bottom: 2rem;
`;

const ChartCard = styled.div`
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 20px;
  padding: 1.5rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  border: 2px solid rgba(139, 195, 74, 0.3);
  transition: all 0.3s ease;
  
  &:hover {
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  }
`;

const ChartTitle = styled.h3`
  color: #2d5016;
  margin-bottom: 1rem;
  text-align: center;
  font-weight: 600;
  font-size: 1.1rem;
`;

const PopularTicketsTable = styled.div`
  background: linear-gradient(135deg, #e8f5e9 0%, #c8e6c9 100%);
  border-radius: 20px;
  padding: 1.5rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  border: 2px solid rgba(139, 195, 74, 0.3);
`;

const Table = styled.table`
  width: 100%;
  border-collapse: collapse;
`;

const TableHeader = styled.th`
  background: rgba(139, 195, 74, 0.2);
  padding: 1rem;
  text-align: left;
  border-bottom: 2px solid rgba(139, 195, 74, 0.3);
  color: #2d5016;
  font-weight: 600;
  border-radius: 10px 10px 0 0;
`;

const TableCell = styled.td`
  padding: 1rem;
  border-bottom: 1px solid rgba(139, 195, 74, 0.2);
  color: #4a6741;
  font-weight: 500;
`;

const RefreshButton = styled.button`
  padding: 0.8rem 1.5rem;
  background: linear-gradient(135deg, #8fbc8f 0%, #6b9b6b 100%);
  color: white;
  border: none;
  border-radius: 20px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  margin-bottom: 2rem;
  display: block;
  margin-left: auto;
  margin-right: auto;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
  }
  
  &:active {
    transform: translateY(0);
  }
  
  &:disabled {
    background: #ccc;
    cursor: not-allowed;
    transform: none;
  }
`;

const LoadingMessage = styled.div`
  text-align: center;
  color: #2d5016;
  font-size: 1.2rem;
  margin-top: 2rem;
  font-weight: 500;
`;

function AdminDashboard() {
  const [dashboardData, setDashboardData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [refreshing, setRefreshing] = useState(false);

  useEffect(() => {
    fetchDashboardData();
    
    // Auto-refresh every 30 seconds
    const interval = setInterval(() => {
      fetchDashboardData(true);
    }, 30000);
    
    return () => clearInterval(interval);
  }, []);

  const fetchDashboardData = async (silent = false) => {
    if (!silent) {
      setLoading(true);
    }
    setRefreshing(true);
    
    try {
      const response = await axios.get('/api/analytics/dashboard');
      setDashboardData(response.data);
      setError(null);
    } catch (err) {
      setError('Failed to load dashboard data');
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  const handleRefresh = () => {
    fetchDashboardData();
  };

  if (loading) {
    return <LoadingMessage>Loading dashboard...</LoadingMessage>;
  }

  if (error) {
    return <LoadingMessage>{error}</LoadingMessage>;
  }

  const revenueChartData = {
    labels: dashboardData.revenueTrend?.map(point => 
      new Date(point.date).toLocaleDateString()
    ) || [],
    datasets: [
      {
        label: 'Daily Revenue',
        data: dashboardData.revenueTrend?.map(point => point.revenue) || [],
        borderColor: '#66bb6a',
        backgroundColor: 'rgba(102, 187, 106, 0.1)',
        tension: 0.4,
        borderWidth: 3,
        pointBackgroundColor: '#66bb6a',
        pointBorderColor: '#fff',
        pointBorderWidth: 2,
        pointRadius: 5,
        pointHoverRadius: 7,
      },
    ],
  };

  const statusChartData = {
    labels: Object.keys(dashboardData.bookingStatusDistribution || {}),
    datasets: [
      {
        data: Object.values(dashboardData.bookingStatusDistribution || {}),
        backgroundColor: [
          '#66bb6a',
          '#8fbc8f',
          '#ef5350',
          '#ffa726',
        ],
        borderWidth: 2,
        borderColor: '#fff',
      },
    ],
  };

  const ticketTypeChartData = {
    labels: dashboardData.ticketTypePerformance?.map(item => 
      item.type.replace(/_/g, ' ')
    ) || [],
    datasets: [
      {
        label: 'Tickets Sold',
        data: dashboardData.ticketTypePerformance?.map(item => item.totalSold) || [],
        backgroundColor: 'rgba(102, 187, 106, 0.8)',
        borderColor: '#66bb6a',
        borderWidth: 2,
        borderRadius: 8,
      },
    ],
  };

  const chartOptions = {
    responsive: true,
    plugins: {
      legend: {
        labels: {
          color: '#2d5016',
          font: {
            size: 12,
            weight: '600'
          }
        }
      }
    },
    scales: {
      x: {
        ticks: {
          color: '#4a6741'
        },
        grid: {
          color: 'rgba(139, 195, 74, 0.1)'
        }
      },
      y: {
        ticks: {
          color: '#4a6741'
        },
        grid: {
          color: 'rgba(139, 195, 74, 0.1)'
        }
      }
    }
  };

  const doughnutOptions = {
    responsive: true,
    plugins: {
      legend: {
        position: 'bottom',
        labels: {
          color: '#2d5016',
          font: {
            size: 12,
            weight: '600'
          },
          padding: 15
        }
      }
    }
  };

  return (
    <DashboardContainer>
      <DashboardTitle>Analytics Dashboard</DashboardTitle>
      
      <RefreshButton onClick={handleRefresh} disabled={refreshing}>
        {refreshing ? 'Refreshing...' : 'Refresh Dashboard'}
      </RefreshButton>
      
      <MetricsGrid>
        <MetricCard>
          <MetricValue>${dashboardData.totalRevenue?.toFixed(2) || '0.00'}</MetricValue>
          <MetricLabel>Total Revenue</MetricLabel>
        </MetricCard>
        
        <MetricCard>
          <MetricValue>${dashboardData.monthlyRevenue?.toFixed(2) || '0.00'}</MetricValue>
          <MetricLabel>Monthly Revenue</MetricLabel>
        </MetricCard>
        
        <MetricCard>
          <MetricValue>{dashboardData.totalBookings || 0}</MetricValue>
          <MetricLabel>Total Bookings</MetricLabel>
        </MetricCard>
        
        <MetricCard>
          <MetricValue>{dashboardData.monthlyBookings || 0}</MetricValue>
          <MetricLabel>Monthly Bookings</MetricLabel>
        </MetricCard>
      </MetricsGrid>

      <ChartsGrid>
        <ChartCard>
          <ChartTitle>Revenue Trend (Last 7 Days)</ChartTitle>
          <Line data={revenueChartData} options={chartOptions} />
        </ChartCard>
        
        <ChartCard>
          <ChartTitle>Booking Status Distribution</ChartTitle>
          <Doughnut data={statusChartData} options={doughnutOptions} />
        </ChartCard>
        
        <ChartCard>
          <ChartTitle>Ticket Type Performance</ChartTitle>
          <Bar data={ticketTypeChartData} options={chartOptions} />
        </ChartCard>
      </ChartsGrid>

      <PopularTicketsTable>
        <ChartTitle>Popular Tickets</ChartTitle>
        <Table>
          <thead>
            <tr>
              <TableHeader>Ticket Name</TableHeader>
              <TableHeader>Total Sold</TableHeader>
              <TableHeader>Revenue</TableHeader>
            </tr>
          </thead>
          <tbody>
            {dashboardData.popularTickets?.map((ticket, index) => (
              <tr key={index}>
                <TableCell>{ticket.name}</TableCell>
                <TableCell>{ticket.totalSold}</TableCell>
                <TableCell>${ticket.totalRevenue?.toFixed(2)}</TableCell>
              </tr>
            ))}
          </tbody>
        </Table>
      </PopularTicketsTable>
    </DashboardContainer>
  );
}

export default AdminDashboard;
